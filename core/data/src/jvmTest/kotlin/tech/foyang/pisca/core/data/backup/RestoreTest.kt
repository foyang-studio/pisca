package tech.foyang.pisca.core.data.backup

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.data.PISCA_SCHEMA_VERSION
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.file.Files
import java.security.MessageDigest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/** Restaurer un fichier (US-41) : les mêmes chiffres qu'avant, un refus sans rien toucher, et jamais un mélange. */
class RestoreTest {
    private val directory = Files.createTempDirectory("restauration").toFile()
    private val old = Phone(File(directory, "ancien"))
    private val phone = Phone(File(directory, "nouveau"))
    private val backup = File(directory, "ferme.pisca")

    @AfterTest
    fun clean() {
        directory.deleteRecursively()
    }

    private suspend fun saveOldPhone() {
        old.fill("Sauvée")
        old.writer().write(backup.path)
    }

    private suspend fun Phone.restore(file: File = backup): String? {
        val safety = restorer().run { commit(prepare(file.path)) }
        folder().finish()
        return safety
    }

    private suspend fun refusal(file: File) = assertFailsWith<RestoreRefusedException> { phone.restorer().prepare(file.path) }.refusal

    /** Un fichier de format 1 écrit à la main autour de [database], avec sa bonne empreinte. */
    private fun craft(
        header: String,
        database: ByteArray,
        manifest: String = """[{"name":"database","size":${database.size}}]""",
    ) = File(directory, "fait-main.pisca").apply {
        fun sized(text: String) = text.encodeToByteArray().let { ByteBuffer.allocate(4).putInt(it.size).array() + it }
        val signed = "PISCASAV".encodeToByteArray() + sized(header) + sized(manifest) + database
        writeBytes(signed + MessageDigest.getInstance("SHA-256").digest(signed))
    }

    private fun header(
        format: Int = 1,
        schema: Int = PISCA_SCHEMA_VERSION,
        more: String = "",
    ) = """{"format":$format,"schema":$schema,"app":"1.0","createdAt":0,"encrypted":false,"farms":1,"batches":0$more}"""

    @Test
    fun `sur un téléphone neuf, tout revient à l'identique, sous un nouveau deviceId`() =
        runTest {
            saveOldPhone()
            phone.directory.mkdirs()
            assertNull(phone.restore())
            assertEquals(old.everything(), phone.everything())
            assertNotEquals(old.deviceId(), phone.deviceId())
            assertEquals(
                setOf("databases", "reglages", "crash.db"),
                phone.directory
                    .list()
                    .orEmpty()
                    .toSet(),
            )
        }

    @Test
    fun `la préparation dit ce que contient le fichier, sans rien changer`() =
        runTest {
            saveOldPhone()
            phone.fill("Actuelle")
            val before = phone.disk()
            val prepared = phone.restorer().prepare(backup.path)
            assertEquals(listOf<String?>("Sauvée"), prepared.farmNames)
            assertEquals(1 to 1, prepared.header.farmCount to prepared.header.batchCount)
            assertEquals(0, prepared.correctedBatches)
            assertEquals(before, phone.disk().filterKeys { it in before })
            phone.restorer().cancel(prepared)
            assertEquals(before, phone.disk())
        }

    @Test
    fun `les données remplacées restent dans une copie, qui se restaure à son tour`() =
        runTest {
            saveOldPhone()
            phone.fill("Actuelle")
            phone.kill()
            val current = phone.everything()
            phone.kill()
            val safety = checkNotNull(phone.restore())
            assertEquals(old.everything(), phone.everything())
            phone.clock.advance(1.seconds)
            phone.restore(File(safety))
            assertEquals(current, phone.everything())
        }

    @Test
    fun `les deux dernières copies de sûreté sont gardées`() =
        runTest {
            saveOldPhone()
            phone.fill("Actuelle")
            val copies =
                List(3) {
                    phone.clock.advance(1.seconds)
                    File(checkNotNull(phone.restore())).name
                }
            assertEquals(copies.drop(1), phone.safetyCopies())
        }

    @Test
    fun `si l'horloge recule ou s'arrête, la dernière copie de sûreté reste, et n'en écrase aucune`() =
        runTest {
            saveOldPhone()
            listOf(0, 0, -3_600).forEachIndexed { round, seconds ->
                phone.fill("Actuelle $round")
                phone.clock.advance(seconds.seconds)
                val last = File(checkNotNull(phone.restore()))
                assertTrue(last.exists(), "la copie de la restauration $round")
            }
            val farms =
                phone.safetyCopies().map {
                    phone
                        .restorer()
                        .prepare(File(phone.directory, it).path)
                        .farmNames
                        .distinct()
                        .single()
                }
            assertEquals(listOf<String?>("Actuelle 1", "Actuelle 2"), farms)
        }

    @Test
    fun `la base préparée tient en un seul fichier`() =
        runTest {
            saveOldPhone()
            val work =
                File(
                    phone
                        .restorer()
                        .prepare(backup.path)
                        .work
                        .toString(),
                )
            assertEquals(setOf("database", "settings", "crash-journal"), work.list().orEmpty().toSet() - "database.lck")
            // L'octet 18 d'une base SQLite : 2 en mode WAL, 1 sinon.
            assertEquals(1, File(work, "database").readBytes()[18])
        }

    @Test
    fun `les totaux se recalculent depuis le journal, et un écart est dit`() =
        runTest {
            old.fill("Sauvée")
            val right = old.everything()
            old.sql { it.execSQL("UPDATE batch_totals SET fedG = 9999") }
            old.writer().write(backup.path)
            val prepared = phone.restorer().prepare(backup.path)
            assertEquals(1, prepared.correctedBatches)
            phone.restorer().commit(prepared)
            phone.folder().finish()
            assertEquals(right, phone.everything())
        }

    @Test
    fun `une sauvegarde de schéma 1 se met au schéma de l'app`() =
        runTest {
            val source = File(directory, "schema1.db")
            val path = "core/testing/fixtures/base-schema-1.sql"
            val script = (File("../../$path").takeIf { it.exists() } ?: File(path)).readLines().filter { it.isNotBlank() }
            BundledSQLiteDriver().open(source.path).use { open -> script.forEach(open::execSQL) }
            phone.directory.mkdirs()
            phone.restore(craft(header(schema = 1, more = ""","inconnu":[1]"""), source.readBytes()))
            assertEquals(listOf("$PISCA_SCHEMA_VERSION"), phone.rows("PRAGMA user_version"))
            assertEquals(listOf("Audrey Aqua Fish"), phone.rows("SELECT name FROM farm"))
        }

    @Test
    fun `un fichier plus récent, étranger, coupé ou abîmé est refusé, et rien ne change`() =
        runTest {
            saveOldPhone()
            phone.fill("Actuelle")
            val before = phone.disk()
            val database = BackupFileReader(backup).contents.getValue("database")
            val other = File(directory, "photo.jpg").apply { writeText("ceci n'est pas une sauvegarde") }
            val empty = File(directory, "vide").apply { writeText("") }
            val more = """{"name":"photos","size":${Long.MAX_VALUE}}"""
            val cases: List<Pair<() -> File, RestoreRefusal>> =
                listOf(
                    { craft(header(format = 2), database) } to RestoreRefusal.Newer,
                    { craft(header(schema = PISCA_SCHEMA_VERSION + 1), database) } to RestoreRefusal.Newer,
                    { craft(header().replace("false", "true"), database) } to RestoreRefusal.Newer,
                    { other } to RestoreRefusal.NotABackup,
                    { empty } to RestoreRefusal.NotABackup,
                    { craft("pas du JSON", database) } to RestoreRefusal.Damaged,
                    { craft("""{"format":1}""", database) } to RestoreRefusal.Damaged,
                    { craft(header(), database, manifest = "[]") } to RestoreRefusal.Damaged,
                    { craft(header(), database, manifest = "[$more]") } to RestoreRefusal.Damaged,
                    { craft(header(), database, manifest = """[{"name":"database","size":${database.size - 1}}]""") } to
                        RestoreRefusal.Damaged,
                    { craft(header(), database, manifest = """[{"name":"database","size":${database.size + 1}}]""") } to
                        RestoreRefusal.Damaged,
                    { craft(header(), database, manifest = """[{"name":"autre","size":${database.size}}]""") } to RestoreRefusal.Damaged,
                    { craft(header(), ByteArray(5_000) { 7 }) } to RestoreRefusal.Damaged,
                )
            cases.forEachIndexed { case, (file, expected) -> assertEquals(expected, refusal(file()), "cas $case") }
            assertEquals(before, phone.disk())
        }

    @Test
    fun `coupé n'importe où, ou un octet changé n'importe où, le fichier est refusé`() =
        runTest {
            saveOldPhone()
            phone.fill("Actuelle")
            val before = phone.disk()
            val whole = backup.readBytes()
            val file = File(directory, "abime.pisca")
            // Les 400 premiers octets un par un (en-tête et liste), puis un saut, puis la fin.
            val places = (0 until 400) + (400 until whole.size step 4_001) + (whole.size - 40 until whole.size)
            for (place in places) {
                file.writeBytes(whole.copyOf(place))
                refusal(file)
                file.writeBytes(whole.copyOf().also { it[place] = (it[place] + 1).toByte() })
                refusal(file)
            }
            assertEquals(before, phone.disk())
        }

    /** Coupure avant chaque geste sur le disque, de la préparation à la décision : l'ancienne ferme ou la nouvelle. */
    @Test
    fun `coupée pendant la préparation ou la décision, la restauration a lieu en entier ou pas du tout`() =
        runTest {
            saveOldPhone()
            val seen = mutableSetOf<String>()
            everyCut(directory) { cut, at ->
                at.fill("Actuelle")
                val current = at.everything()
                runCatching { at.restorer(cut).run { commit(prepare(backup.path)) } }.onFailure { if (it !is IOException) throw it }
                at.folder().finish()
                val now = at.everything()
                assertTrue(now == current || now == old.everything())
                seen += now.getValue("settings").single()
                assertEquals(
                    emptyList(),
                    at.directory
                        .list()
                        .orEmpty()
                        .filter { it.startsWith("restauration") || it.endsWith(".partiel") },
                )
            }
            assertEquals(setOf("réglages de Actuelle", "réglages de Sauvée"), seen)
        }

    /** Coupure avant chaque geste de l'échange, l'ancienne app ayant été tuée : le démarrage suivant le termine. */
    @Test
    fun `coupé pendant l'échange, le démarrage suivant le termine, sans rien de l'ancien journal`() =
        runTest {
            saveOldPhone()
            var cuts = 0
            everyCut(directory) { cut, at ->
                at.fill("Actuelle")
                at.restorer().run { commit(prepare(backup.path)) }
                at.kill()
                runCatching { at.folder(cut).finish() }.onFailure { if (it !is IOException) throw it }
                if (cut.happened) cuts++
                at.folder().finish()
                assertEquals(old.everything(), at.everything())
            }
            assertTrue(cuts >= 10, "seulement $cuts coupures jouées")
        }

    @Test
    fun `une seconde décision avant la relance remplace la première`() =
        runTest {
            saveOldPhone()
            phone.fill("Actuelle")
            val other = Phone(File(directory, "autre")).apply { fill("Autre") }
            val second = File(directory, "autre.pisca").also { other.writer().write(it.path) }
            phone.restorer().run { commit(prepare(backup.path)) }
            phone.restore(second)
            assertEquals(other.everything(), phone.everything())
        }

    @Test
    fun `sans restauration en attente, le démarrage ne touche à rien`() =
        runTest {
            phone.folder().finish()
            phone.fill("Actuelle")
            val before = phone.disk()
            phone.folder().finish()
            assertEquals(before, phone.disk())
        }
}
