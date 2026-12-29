package tech.foyang.pisca.core.data.backup

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.test.runTest
import okio.Buffer
import okio.FileSystem
import okio.ForwardingFileSystem
import okio.ForwardingSink
import okio.Path
import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours

/** Restaurer quand la base actuelle ne se lit plus : ses fichiers sont mis de côté tels quels, avec un accord distinct. */
class RestoreOverUnreadableTest {
    private val directory = Files.createTempDirectory("illisible").toFile()
    private val old = Phone(File(directory, "ancien"))
    private val phone = Phone(File(directory, "actuel"))
    private val backup = File(directory, "ferme.pisca")

    private val damages: Map<String, (File) -> Unit> =
        mapOf(
            "coupée" to { it.writeBytes(it.readBytes().copyOf(it.length().toInt() / 2)) },
            "en-tête abîmé" to { it.writeBytes(it.readBytes().also { bytes -> bytes.fill(7, 0, 16) }) },
            "page abîmée" to { it.writeBytes(it.readBytes().also { bytes -> bytes.fill(7, 8_192, 12_288) }) },
            // Ni les fermes ni les lots n'y sont : seul le contrôle d'intégrité la voit.
            "outbox abîmée" to { file ->
                val page =
                    BundledSQLiteDriver().open(file.path).use { open ->
                        open.prepare("SELECT rootpage FROM sqlite_master WHERE name = 'outbox'").use {
                            it.step()
                            it.getLong(0).toInt()
                        }
                    }
                file.writeBytes(file.readBytes().also { it.fill(7, (page - 1) * 4_096, page * 4_096) })
            },
            "vide" to { it.writeBytes(ByteArray(0)) },
            "sans aucune table" to { file ->
                file.delete()
                BundledSQLiteDriver().open(file.path).use { it.execSQL("PRAGMA user_version = 5") }
            },
        )

    @AfterTest
    fun clean() {
        directory.deleteRecursively()
    }

    private suspend fun saveOldPhone() {
        old.fill("Sauvée")
        old.writer().write(backup.path)
    }

    /** Une ferme dont la base est coupée, et ce qui lui reste de journal à côté. */
    private suspend fun Phone.fillThenDamage(damage: (File) -> Unit = damages.getValue("coupée")) {
        fill("Actuelle")
        damage(database)
        File("${database.path}-wal").writeText("reste de journal")
        File("${database.path}-shm").writeText("reste d'index")
    }

    private fun Phone.data() =
        listOf(database, File("${database.path}-wal"), File("${database.path}-shm"), settings, crashes).fingerprints()

    private fun Phone.rawCopies() = directory.listFiles().orEmpty().filter { it.name.startsWith("avant-restauration-illisible-") }

    private fun File.contents() = listFiles().orEmpty().toList().fingerprints()

    /** L'index `-shm` est seulement là : SQLite le refait dès qu'il lit la base. */
    private fun List<File>.fingerprints() = associate { it.name to if (it.name.endsWith("-shm")) "" else it.fingerprint() }

    private suspend fun Phone.replaceUnreadable(): File {
        val copy = restorer().run { commit(prepare(backup.path), acceptRawCopy = true) }
        folder().finish()
        return File(checkNotNull(copy))
    }

    @Test
    fun `coupée, abîmée ou vide, la base est signalée, copiée telle quelle, puis remplacée`() =
        runTest {
            saveOldPhone()
            damages.forEach { (name, damage) ->
                val at = Phone(File(directory, name))
                at.fillThenDamage(damage)
                val before = at.data()
                val prepared = at.restorer().prepare(backup.path)
                assertTrue(prepared.currentUnreadable, name)
                assertEquals(before, at.data(), name)
                val copy = File(checkNotNull(at.restorer().commit(prepared, acceptRawCopy = true)))
                assertEquals(before, at.data(), name)
                at.folder().finish()
                assertEquals(before, copy.contents(), name)
                assertEquals(old.everything(), at.everything(), name)
            }
        }

    @Test
    fun `sans l'accord distinct, rien ne change, et l'accord peut encore être donné`() =
        runTest {
            saveOldPhone()
            phone.fillThenDamage()
            val before = phone.data()
            val prepared = phone.restorer().prepare(backup.path)
            val refused = assertFailsWith<RestoreRefusedException> { phone.restorer().commit(prepared) }
            assertEquals(RestoreRefusal.CurrentUnreadable, refused.refusal)
            assertEquals(before, phone.data())
            assertEquals(emptyList(), phone.rawCopies())
            phone.restorer().commit(prepared, acceptRawCopy = true)
            phone.folder().finish()
            assertEquals(old.everything(), phone.everything())
        }

    @Test
    fun `l'accord ne change rien pour une base saine, qui garde une vraie copie de sûreté`() =
        runTest {
            saveOldPhone()
            phone.fill("Actuelle")
            assertFalse(phone.restorer().prepare(backup.path).currentUnreadable)
            assertEquals(listOf(phone.replaceUnreadable().name), phone.safetyCopies())
            assertTrue(phone.safetyCopies().single().endsWith(".pisca"))
        }

    @Test
    fun `une base plus récente que l'app n'est pas illisible, et n'est jamais remplacée`() =
        runTest {
            saveOldPhone()
            phone.fill("Actuelle")
            val prepared = phone.restorer().prepare(backup.path)
            phone.sql { it.execSQL("PRAGMA user_version = 99") }
            val before = phone.database.readBytes()
            val refusals =
                listOf(
                    assertFailsWith<RestoreRefusedException> { phone.restorer().prepare(backup.path) },
                    assertFailsWith<RestoreRefusedException> { phone.restorer().commit(prepared, acceptRawCopy = true) },
                )
            assertEquals(List(2) { RestoreRefusal.CurrentNewer }, refusals.map { it.refusal })
            phone.folder().finish()
            assertContentEquals(before, phone.database.readBytes())
        }

    /** Un disque plein à trois moments, puis un disque qui écrit autre chose que ce qu'on lui donne. */
    @Test
    fun `si la copie brute échoue ou n'est pas fidèle, rien ne change`() =
        runTest {
            saveOldPhone()
            phone.fillThenDamage()
            val before = phone.data()
            val prepared = phone.restorer().prepare(backup.path)
            val disks = listOf(0L, 100L, phone.database.length()).map { FullDisk(it) } + LyingDisk()
            disks.forEach { disk ->
                assertFailsWith<IOException> { phone.restorer(disk).commit(prepared, acceptRawCopy = true) }
                assertEquals(before, phone.data())
                assertEquals(emptyList(), phone.rawCopies())
            }
            phone.folder().finish()
            assertEquals(before, phone.data())
        }

    /** La copie brute et la décision sont deux gestes : une coupure entre les deux laisse la copie, et l'ancienne base. */
    @Test
    fun `coupée avant n'importe quel geste, la base illisible reste ou la sauvegarde est là, et la copie est entière`() =
        runTest {
            saveOldPhone()
            val seen = mutableSetOf<Pair<Boolean, Boolean>>()
            everyCut(directory) { cut, at ->
                at.fillThenDamage()
                val before = at.data()
                val prepared = at.restorer().prepare(backup.path)
                runCatching { at.restorer(cut).commit(prepared, acceptRawCopy = true) }.onFailure { if (it !is IOException) throw it }
                at.folder().finish()
                val copies = at.rawCopies()
                val restored = at.settings.readText() == "réglages de Sauvée"
                copies.forEach { assertEquals(before, it.contents()) }
                if (restored) assertEquals(old.everything(), at.everything()) else assertEquals(before, at.data())
                seen += copies.isNotEmpty() to restored
            }
            assertEquals(setOf(false to false, true to false, true to true), seen)
        }

    @Test
    fun `une seule copie brute est gardée, la dernière, sans compter parmi les copies saines`() =
        runTest {
            saveOldPhone()
            repeat(2) {
                phone.fill("Saine")
                phone.replaceUnreadable()
            }
            val sound = phone.safetyCopies()
            phone.fillThenDamage()
            phone.replaceUnreadable()
            phone.clock.advance((-1).hours)
            phone.fillThenDamage(damages.getValue("en-tête abîmé"))
            val last = phone.replaceUnreadable()
            assertEquals(listOf(last), phone.rawCopies())
            assertEquals(2, sound.size)
            assertEquals(sound, phone.safetyCopies() - last.name)
        }

    /** Un disque qui change le dernier octet de chaque écriture sans rien en dire. */
    private class LyingDisk : ForwardingFileSystem(SYSTEM) {
        override fun sink(
            file: Path,
            mustCreate: Boolean,
        ) = object : ForwardingSink(super.sink(file, mustCreate)) {
            override fun write(
                source: Buffer,
                byteCount: Long,
            ) {
                val bytes = source.readByteArray(byteCount)
                if (bytes.isNotEmpty()) bytes[bytes.lastIndex]++
                super.write(Buffer().write(bytes), byteCount)
            }
        }
    }

    private companion object {
        val SYSTEM = FileSystem.SYSTEM
    }
}
