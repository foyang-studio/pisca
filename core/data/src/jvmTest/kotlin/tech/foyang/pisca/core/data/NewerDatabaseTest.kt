package tech.foyang.pisca.core.data

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Une base plus récente que l'app se reconnaît avant Room, sans être touchée (`tests.md` §2.5). */
class NewerDatabaseTest {
    private val directory: File = createTempDirectory("pisca-newer").toFile()
    private val file = File(directory, PISCA_DATABASE_FILE)

    @AfterTest
    fun clean() {
        directory.deleteRecursively()
    }

    private fun write(vararg statements: String) =
        BundledSQLiteDriver().open(file.path).use { connection -> statements.forEach { connection.execSQL(it) } }

    @Test
    fun `sans base, rien à refuser, et rien n'est créé`() {
        assertFalse(newerPiscaDatabase(directory.path))
        assertFalse(file.exists())
    }

    @Test
    fun `la base de cette version, ou d'avant, passe`() =
        runTest {
            val db = piscaDatabase(directory.path, Dispatchers.IO)
            db.deviceDao().installation()
            db.close()
            assertFalse(newerPiscaDatabase(directory.path))
            write("PRAGMA user_version = ${PISCA_SCHEMA_VERSION - 1}")
            assertFalse(newerPiscaDatabase(directory.path))
        }

    @Test
    fun `une base d'une version de plus est refusée, et son fichier ne change pas d'un octet`() {
        write("CREATE TABLE futur (x TEXT)", "INSERT INTO futur VALUES ('ferme')", "PRAGMA user_version = ${PISCA_SCHEMA_VERSION + 1}")
        val before = file.readBytes()
        assertTrue(newerPiscaDatabase(directory.path))
        assertContentEquals(before, file.readBytes())
        assertEquals(listOf(PISCA_DATABASE_FILE), directory.list().orEmpty().toList())
    }

    /** Une app tuée laisse son journal à côté de la base : la version peut n'être que là. */
    @Test
    fun `une version encore dans le journal WAL est lue aussi`() {
        write("PRAGMA journal_mode = WAL", "CREATE TABLE futur (x TEXT)")
        BundledSQLiteDriver().open(file.path).use { open ->
            open.execSQL("PRAGMA user_version = ${PISCA_SCHEMA_VERSION + 1}")
            val before = file.readBytes()
            assertTrue(newerPiscaDatabase(directory.path))
            assertContentEquals(before, file.readBytes())
        }
    }

    /** Personne d'autre ne tient la base : l'ouvrir en écriture verserait son journal dedans, puis l'effacerait. */
    @Test
    fun `le journal d'une app tuée reste tel quel, et la base aussi`() {
        val killed = File(directory, "tuee").apply { mkdirs() }
        val copies = listOf(PISCA_DATABASE_FILE, "$PISCA_DATABASE_FILE-wal").map { File(killed, it) }
        write("PRAGMA journal_mode = WAL", "CREATE TABLE futur (x TEXT)")
        BundledSQLiteDriver().open(file.path).use { open ->
            open.execSQL("PRAGMA user_version = ${PISCA_SCHEMA_VERSION + 1}")
            copies.forEach { File(directory, it.name).copyTo(it) }
        }
        val before = copies.map { it.readBytes() }
        assertTrue(before.last().isNotEmpty())
        assertTrue(newerPiscaDatabase(killed.path))
        copies.zip(before).forEach { (copy, bytes) -> assertContentEquals(bytes, copy.readBytes()) }
    }
}
