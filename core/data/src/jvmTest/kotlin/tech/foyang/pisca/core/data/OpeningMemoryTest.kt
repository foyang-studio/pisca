package tech.foyang.pisca.core.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.data.settings.DataStoreAppearance
import tech.foyang.pisca.core.data.settings.DeviceSettings
import tech.foyang.pisca.core.model.ThemeMode
import tech.foyang.pisca.core.testing.FixedClock
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** L'ouverture longue, une fois par version, sur un vrai fichier partagé avec l'apparence. */
class OpeningMemoryTest {
    private val clock = FixedClock()
    private val directory = Files.createTempDirectory("opening").toFile()

    @AfterTest
    fun cleanUp() {
        directory.deleteRecursively()
    }

    /** Un lancement de l'app : le fichier est rouvert à chaque fois. */
    private suspend fun <T> TestScope.launched(block: suspend (DeviceSettings) -> T): T {
        val job = Job()
        return block(DeviceSettings.inDirectory(directory.path, CoroutineScope(coroutineContext + job), clock)).also { job.cancelAndJoin() }
    }

    @Test
    fun `rien n'est vu au depart, puis la derniere version vue survit a une relance, sans toucher a l'apparence`() =
        runTest {
            val saved = launched { it.appearance.update { old -> old.copy(theme = ThemeMode.Dark) } }
            assertNull(launched { it.opening.lastSeen() })
            launched { it.opening.markSeen("1") }
            assertEquals("1", launched { it.opening.lastSeen() })
            launched { it.opening.markSeen("2") }
            assertEquals("2", launched { it.opening.lastSeen() })
            assertEquals(saved, launched { it.appearance.appearance.first() })
        }

    @Test
    fun `un fichier illisible se lit comme rien vu, et n'arrete pas l'app`() =
        runTest {
            directory.resolve(DataStoreAppearance.FILE_NAME).writeBytes(ByteArray(64) { 0xFF.toByte() })
            assertNull(launched { it.opening.lastSeen() })
            launched { it.opening.markSeen("1") }
        }
}
