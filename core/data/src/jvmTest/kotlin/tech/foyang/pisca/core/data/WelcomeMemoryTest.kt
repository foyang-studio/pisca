package tech.foyang.pisca.core.data

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.data.settings.DataStoreAppearance
import tech.foyang.pisca.core.data.settings.DataStoreWelcomeMemory
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory
import tech.foyang.pisca.core.domain.welcome.WelcomeProgress
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** L'accueil laissé en route, sur un vrai fichier rouvert à chaque lancement (ENF-2.5). */
class WelcomeMemoryTest {
    private val directory = Files.createTempDirectory("pisca").toFile()
    private val left =
        WelcomeProgress(
            farmName = "Ferme \"Essai\"",
            countryCode = "CM",
            speciesId = "clarias",
            cycleStarted = true,
            measuringBoxGrams = 0,
            tanks =
                listOf(
                    TankDraft("Bac 1", TankType.Tarp, TankShape.Rectangular(437, 0, 95)),
                    TankDraft("", TankType.Pond, TankShape.Round(300, 0), FeedingMode.OwnPercent),
                    TankDraft("Cuve", TankType.Plastic, TankShape.Known(4_000), FeedingMode.Calculated),
                ),
            step = "Tank",
            tankIndex = 1,
            revisitingTank = true,
        )

    @AfterTest
    fun tearDown() {
        directory.deleteRecursively()
    }

    private suspend fun <T> TestScope.launched(
        raw: String? = null,
        block: suspend (WelcomeMemory) -> T,
    ): T {
        val job = Job()
        val store = DataStoreAppearance.store(directory.path, CoroutineScope(coroutineContext + job))
        if (raw != null) store.edit { it[stringPreferencesKey("welcomeProgress")] = raw }
        return block(DataStoreWelcomeMemory(store)).also { job.cancelAndJoin() }
    }

    @Test
    fun `tout revient apres une relance, meme incomplet, puis s'oublie`() =
        runTest {
            assertNull(launched { it.read() })
            launched { it.keep(left) }
            assertEquals(left, launched { it.read() })
            launched { it.keep(left.copy(countryCode = null, speciesId = null, measuringBoxGrams = null, step = null)) }
            assertEquals(null, launched { it.read() }?.measuringBoxGrams)
            launched { it.forget() }
            assertNull(launched { it.read() })
        }

    @Test
    fun `un accueil illisible, ou d'une autre version, se lit comme aucun`() =
        runTest {
            val wrongType = """{"farmName":"x","cycleStarted":"oui","tanks":[],"tankIndex":0,"revisitingTank":false}"""
            for (raw in listOf("", "{", "[]", "{}", """{"tanks":[{"name":"x","type":"zeppelin"}]}""", wrongType)) {
                assertNull(launched(raw) { it.read() }, raw)
            }
        }

    @Test
    fun `un fichier abime n'arrete pas l'accueil`() =
        runTest {
            directory.resolve(DataStoreAppearance.FILE_NAME).writeBytes(ByteArray(64) { 0xFF.toByte() })
            assertNull(launched { it.read() })
            launched { it.keep(left) }
            launched { it.forget() }
        }
}
