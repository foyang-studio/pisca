package tech.foyang.pisca.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.koin.core.Koin
import tech.foyang.pisca.core.data.PISCA_DATABASE_FILE
import tech.foyang.pisca.core.data.backup.BackupSources
import tech.foyang.pisca.core.data.backup.BackupWriter
import tech.foyang.pisca.core.data.backup.RestoreFolder
import tech.foyang.pisca.core.data.backup.Restorer
import tech.foyang.pisca.core.data.piscaDatabaseAt
import tech.foyang.pisca.core.data.settings.DataStoreAppearance
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.settings.AppearanceStore
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Une restauration décidée se termine au démarrage, quel que soit ce que l'app lit en premier. */
class RestoreAtStartTest {
    private val root = Files.createTempDirectory("pisca").toFile()
    private val old = File(root, "ancien").path
    private val backup = File(root, "ferme.pisca").path

    @AfterTest
    fun clean() {
        root.deleteRecursively()
    }

    private fun sources(directory: String) =
        BackupSources(
            "$directory/$PISCA_DATABASE_FILE",
            "$directory/${DataStoreAppearance.FILE_NAME}",
            "$directory/${CrashRecorder.FILE_NAME}",
        )

    private fun writer(directory: String) = BackupWriter(sources(directory), "1.0", systemClock, Dispatchers.IO)

    private fun <T> app(
        directory: String,
        block: suspend Koin.() -> T,
    ): T {
        val graph = AppGraph(appStorage(directory)).koin
        try {
            return runBlocking { graph.koin.block() }
        } finally {
            graph.close()
        }
    }

    private suspend fun Koin.farmName() = get<FarmRepository>().farms().single().name

    private suspend fun Koin.palette() = get<AppearanceStore>().appearance.first().palette

    private fun decided(name: String): String {
        val running = File(root, "$name-ouverte")
        app(running.path) { get<FarmRepository>().create("Actuelle", "CM", "Africa/Douala") }
        // Le graphe ne ferme pas la base : la copie de ses fichiers est ce que laisse un processus arrêté.
        val directory = File(root, name).also { running.copyRecursively(it) }.path
        val folder = RestoreFolder(directory, sources(directory))
        val restorer = Restorer(folder, writer(directory), systemClock, Dispatchers.IO) { piscaDatabaseAt(it, Dispatchers.IO) }
        runBlocking { restorer.commit(restorer.prepare(backup)) }
        return directory
    }

    @Test
    fun `la base et les réglages restaurés sont là, que l'app lise d'abord l'une ou les autres`() {
        app(old) {
            get<FarmRepository>().create("Sauvée", "CM", "Africa/Douala")
            get<AppearanceStore>().update { it.copy(palette = "Lagune") }
        }
        runBlocking { writer(old).write(backup) }
        assertEquals("Sauvée" to "Lagune", app(decided("base-d-abord")) { farmName() to palette() })
        assertEquals("Lagune" to "Sauvée", app(decided("reglages-d-abord")) { palette() to farmName() })
    }
}
