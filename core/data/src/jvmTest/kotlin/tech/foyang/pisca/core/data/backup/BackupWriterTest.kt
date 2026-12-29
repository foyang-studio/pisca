package tech.foyang.pisca.core.data.backup

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.data.HusbandryFixture
import tech.foyang.pisca.core.data.PISCA_DATABASE_FILE
import tech.foyang.pisca.core.data.TestBase
import tech.foyang.pisca.core.data.crash.CrashJournal
import tech.foyang.pisca.core.data.piscaDatabase
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

/** La sauvegarde d'une base sur disque, ouverte par Room comme dans l'app. */
class BackupWriterTest {
    private val directory = Files.createTempDirectory("sauvegarde").toFile()
    private val database = File(directory, PISCA_DATABASE_FILE)
    private val settings = File(directory, "reglages")
    private val crashes = File(directory, "crash.db")
    private val exports = File(directory, "exports").apply { mkdirs() }
    private val target = File(exports, "ferme.pisca")
    private val base = TestBase(piscaDatabase(directory.path, Dispatchers.IO))
    private val writer =
        BackupWriter(BackupSources(database.path, settings.path, crashes.path), "1.2.0", base.clock, Dispatchers.IO)

    @AfterTest
    fun clean() {
        base.db.close()
        directory.deleteRecursively()
    }

    private suspend fun fillFarm() {
        with(HusbandryFixture.create(base)) { start().record(HusbandryFixture.meal(FeedQuantity.Grams(450))) }
        base.farms.create("Ferme B", "CM", "Africa/Douala")
    }

    private fun <T> open(
        file: File,
        block: (SQLiteConnection) -> T,
    ): T = BundledSQLiteDriver().open(file.path).use(block)

    private fun SQLiteConnection.rows(sql: String): List<String> =
        prepare(sql).use { statement ->
            buildList {
                while (statement.step()) {
                    add((0 until statement.getColumnCount()).joinToString("|") { if (statement.isNull(it)) "∅" else statement.getText(it) })
                }
            }
        }

    /** Chaque table et toutes ses lignes, en texte. */
    private fun SQLiteConnection.everything(): Map<String, List<String>> =
        rows("SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name").associateWith { rows("SELECT * FROM `$it`").sorted() }

    private fun BackupFileReader.extracted(name: String) = File(directory, "relu-$name").apply { writeBytes(contents.getValue(name)) }

    @Test
    fun `le fichier contient toutes les tables, les réglages et le journal de plantage`() =
        runTest {
            fillFarm()
            settings.writeBytes(byteArrayOf(1, 2, 3))
            CrashJournal(BundledSQLiteDriver(), crashes.path, base.clock).record("1.1.0", "Today", IllegalStateException("panne"))

            writer.write(target.path)

            val backup = BackupFileReader(target)
            assertEquals(listOf("database", "settings", "crash-journal"), backup.contents.keys.toList())
            val source = open(database) { it.everything() }
            assertEquals(2, source.getValue("farm").size)
            assertEquals(1, source.getValue("meal_event").size)
            assertEquals(source, open(backup.extracted("database")) { it.everything() })
            assertContentEquals(settings.readBytes(), backup.contents["settings"])
            val journal = CrashJournal(BundledSQLiteDriver(), backup.extracted("crash-journal").path, base.clock)
            assertEquals("Today", journal.reports().single().screen)
        }

    @Test
    fun `l'en-tête dit le format, le schéma, la version de l'app et la date`() =
        runTest {
            base.farms.create("Ferme A", "CM", "Africa/Douala")
            val header = writer.write(target.path)
            val schema = open(database) { it.rows("PRAGMA user_version").single() }
            val at = base.clock.now()
            assertEquals(BackupHeader(schema.toInt(), "1.2.0", at), header)
            assertEquals(
                """{"format":1,"schema":$schema,"app":"1.2.0","createdAt":${at.toEpochMilliseconds()},"encrypted":false}""",
                BackupFileReader(target).header,
            )
        }

    @Test
    fun `sans réglage ni plantage, la base part seule, et rien n'est créé à côté`() =
        runTest {
            base.farms.create("Ferme A", "CM", "Africa/Douala")
            writer.write(target.path)
            assertEquals(setOf("database"), BackupFileReader(target).contents.keys)
            assertTrue(!settings.exists() && !crashes.exists())
        }

    @Test
    fun `une sauvegarde prise pendant une saisie est celle d'un instant`() =
        runTest {
            base.farms.create("Ferme 0", "CM", "Africa/Douala")
            val typing =
                launch(Dispatchers.IO) {
                    while (true) base.farms.create("Ferme", "CM", "Africa/Douala")
                }
            repeat(5) {
                writer.write(target.path)
                open(BackupFileReader(target).extracted("database")) { copy ->
                    assertEquals(listOf("ok"), copy.rows("PRAGMA integrity_check"))
                    // Une ferme et sa ligne d'outbox s'écrivent ensemble (ENF-2.2) : la copie n'en sépare aucune.
                    assertEquals(
                        copy.rows("SELECT farmId FROM farm ORDER BY farmId"),
                        copy.rows("SELECT entityId FROM outbox ORDER BY entityId"),
                    )
                }
            }
            typing.cancelAndJoin()
        }

    /** Personne d'autre ne tient la base : l'ouvrir en écriture verserait son journal dedans, puis l'effacerait. */
    @Test
    fun `sauvegarder la base d'une app tuée ne la touche pas, et prend ce que dit son journal`() =
        runTest {
            base.farms.create("Ferme A", "CM", "Africa/Douala")
            val killed = File(directory, "tuee").apply { mkdirs() }
            val copies = listOf(database.name, "${database.name}-wal").map { File(directory, it).copyTo(File(killed, it)) }
            val before = copies.map { it.readBytes() }
            assertTrue(before.last().isNotEmpty())
            val sources = BackupSources(copies.first().path, settings.path, crashes.path)
            BackupWriter(sources, "1.2.0", base.clock, Dispatchers.IO).write(target.path)
            copies.zip(before).forEach { (copy, bytes) -> assertContentEquals(bytes, copy.readBytes()) }
            open(BackupFileReader(target).extracted("database")) { assertEquals(listOf("Ferme A"), it.rows("SELECT name FROM farm")) }
        }

    @Test
    fun `une nouvelle sauvegarde remplace l'ancienne, sans rien laisser d'autre`() =
        runTest {
            base.farms.create("Ferme A", "CM", "Africa/Douala")
            target.writeText("ancienne")
            // Laissé par une app tuée au milieu d'une sauvegarde.
            File(exports, "ferme.pisca.partiel").apply { mkdirs() }.resolve("database").writeText("reste")
            writer.write(target.path)
            assertEquals(setOf("database"), BackupFileReader(target).contents.keys)
            assertEquals(listOf("ferme.pisca"), exports.list().orEmpty().toList())
        }

    @Test
    fun `un échec en cours de route laisse la sauvegarde précédente, sans rien laisser d'autre`() =
        runTest {
            base.farms.create("Ferme A", "CM", "Africa/Douala")
            target.writeText("ancienne")
            crashes.writeText("ceci n'est pas une base, et ne se copie donc pas comme une base")
            assertFails { writer.write(target.path) }
            assertEquals("ancienne", target.readText())
            assertEquals(listOf("ferme.pisca"), exports.list().orEmpty().toList())
        }
}
