package tech.foyang.pisca.core.data.backup

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import okio.ByteString.Companion.toByteString
import okio.FileSystem
import tech.foyang.pisca.core.data.HusbandryFixture
import tech.foyang.pisca.core.data.PISCA_DATABASE_FILE
import tech.foyang.pisca.core.data.TestBase
import tech.foyang.pisca.core.data.crash.CrashJournal
import tech.foyang.pisca.core.data.piscaDatabase
import tech.foyang.pisca.core.data.piscaDatabaseAt
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.testing.FixedClock
import java.io.File

/** Un appareil dans son dossier : la base au bout de son propre chemin, comme sur Android, les réglages et le journal. */
class Phone(
    val directory: File,
) {
    val clock = FixedClock()
    val database = File(directory, "databases/$PISCA_DATABASE_FILE")
    val settings = File(directory, "reglages")
    val crashes = File(directory, "crash.db")
    private val sources = BackupSources(database.path, settings.path, crashes.path)

    fun folder(files: FileSystem = FileSystem.SYSTEM) = RestoreFolder(directory.path, sources, files)

    fun writer(files: FileSystem = FileSystem.SYSTEM) = BackupWriter(sources, "1.2.0", clock, Dispatchers.IO, files)

    fun restorer(files: FileSystem = FileSystem.SYSTEM) =
        Restorer(folder(files), writer(files), clock, Dispatchers.IO) { piscaDatabaseAt(it, Dispatchers.IO) }

    /** Une ferme du nom de [name], avec un lot, un repas et des morts, des réglages et un plantage. */
    suspend fun fill(name: String) {
        directory.mkdirs()
        val base = TestBase(piscaDatabase(database.parent, Dispatchers.IO))
        with(HusbandryFixture.create(base)) {
            val batch = start()
            batch.record(HusbandryFixture.meal(FeedQuantity.Grams(450)))
            base.exec("UPDATE farm SET name = '$name'")
        }
        base.db.close()
        settings.writeText("réglages de $name")
        CrashJournal(BundledSQLiteDriver(), crashes.path, clock).record("1.2.0", name, IllegalStateException())
    }

    /** L'app est tuée : son journal reste à côté de la base, avec une écriture qui n'est encore que là. */
    fun kill() {
        val copies = File(directory, "copies").apply { mkdirs() }
        val names = listOf(database.name, "${database.name}-wal", "${database.name}-shm")
        sql { open ->
            open.prepare("PRAGMA journal_mode = WAL").use { it.step() }
            open.prepare("UPDATE farm SET countryCode = 'GA'").use { it.step() }
            names.forEach { File(database.parentFile, it).copyTo(File(copies, it)) }
        }
        names.forEach { File(copies, it).copyTo(File(database.parentFile, it), overwrite = true) }
        copies.deleteRecursively()
    }

    fun <T> sql(block: (SQLiteConnection) -> T): T = BundledSQLiteDriver().open(database.path).use(block)

    fun rows(sql: String): List<String> =
        sql { connection ->
            connection.prepare(sql).use { statement ->
                buildList {
                    while (statement.step()) {
                        add(
                            (0 until statement.getColumnCount()).joinToString(
                                "|",
                            ) { if (statement.isNull(it)) "∅" else statement.getText(it) },
                        )
                    }
                }
            }
        }

    /** Tout ce qui se restaure : chaque table, sauf le `deviceId`, les réglages, et l'écran du dernier plantage. */
    fun everything(): Map<String, List<String>> {
        val tables = rows("SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name") - "installation"
        return tables.associateWith { rows("SELECT * FROM `$it`").sorted() } +
            mapOf(
                "active" to rows("SELECT activeFarmId FROM installation"),
                "settings" to listOf(settings.readText()),
                "crash" to
                    listOf(
                        CrashJournal(BundledSQLiteDriver(), crashes.path, clock)
                            .reports()
                            .first()
                            .screen
                            .orEmpty(),
                    ),
            )
    }

    fun deviceId(): String = rows("SELECT deviceId FROM installation").single()

    /** Chaque fichier de l'appareil et son empreinte, sans l'index `-shm` ni un `-wal` vide : lire une base suffit à les créer. */
    fun disk(): Map<String, String> =
        directory
            .walkTopDown()
            .filter {
                it.isFile &&
                    !it.name.endsWith(
                        "-shm",
                    ) && !(it.name.endsWith("-wal") && it.length() == 0L)
            }.associate {
                it
                    .relativeTo(
                        directory,
                    ).invariantSeparatorsPath to it.fingerprint()
            }

    fun safetyCopies(): List<String> =
        directory
            .list()
            .orEmpty()
            .filter { it.startsWith("avant-restauration") }
            .sorted()
}

/** La taille et l'empreinte du fichier : ses octets, en lisible dans un échec. */
fun File.fingerprint(): String = "${length()}:${readBytes().toByteString().sha256().hex()}"
