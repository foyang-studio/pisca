package tech.foyang.pisca.feature.settings

import androidx.compose.runtime.collectAsState
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory
import tech.foyang.pisca.core.domain.welcome.WelcomeProgress
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.feature.settings.welcome.ViewModelWelcomeActions
import tech.foyang.pisca.feature.settings.welcome.ViewModelWelcomeMoves
import tech.foyang.pisca.feature.settings.welcome.WelcomeContent
import tech.foyang.pisca.feature.settings.welcome.WelcomeScreen
import tech.foyang.pisca.feature.settings.welcome.WelcomeViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/** Les moments où l'accueil ne se laisse pas écrire : avant d'avoir lu ce qui restait, et pendant l'enregistrement. */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class WelcomeLockTest {
    private val catalog =
        object : WelcomeCatalog {
            override suspend fun countries() = listOf(CountryChoice("CM", "XAF", "fr", "Africa/Douala", "IGS"))

            override suspend fun species() = listOf(SpeciesChoice("clarias", mapOf("fr" to "Silure"), provisional = false))
        }

    private fun viewModel(
        memory: WelcomeMemory,
        creation: CompletableDeferred<Unit> = CompletableDeferred(Unit),
    ) = WelcomeViewModel(
        catalog,
        CompleteWelcome(setup = {
            creation.await()
            Farm(FarmId.new(), it.name, it.countryCode, it.timeZone, it.speciesId)
        }),
        memory,
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `avant la lecture, aucune question ne s'affiche`() {
        val reading = CompletableDeferred<WelcomeProgress?>()
        val memory =
            object : WelcomeMemory by WelcomeMemory.None {
                override suspend fun read() = reading.await()
            }
        val viewModel = viewModel(memory)
        runDesktopComposeUiTest(width = 360, height = 1_600) {
            setContent { ScreenPreviewFrame(ScreenPreviewMode.Light) { WelcomeScreen(viewModel, {}, {}) } }
            onNode(hasSetTextAction()).assertDoesNotExist()
            reading.complete(WelcomeProgress(farmName = FARM))
            waitForIdle()
            onNode(hasSetTextAction() and hasText(FARM)).assertExists()
        }
    }

    @Test
    fun `pendant l'enregistrement, le nom ne s'ecrit plus`() {
        val viewModel = viewModel(WelcomeMemory.None, creation = CompletableDeferred())
        viewModel.newTank(FARM)
        viewModel.changeTanks { tanks -> tanks.map { it.copy(shape = TankShape.Known(4_000)) } }
        runDesktopComposeUiTest(width = 360, height = 1_600) {
            setContent {
                ScreenPreviewFrame(ScreenPreviewMode.Light) {
                    val state = viewModel.state.collectAsState().value
                    WelcomeContent(state, ViewModelWelcomeActions(viewModel, {}, {}), ViewModelWelcomeMoves(viewModel))
                }
            }
            // Désactivé, le champ garde son texte mais perd son action d'écriture.
            val name = SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText) and hasText(FARM)
            onNode(name).assertIsEnabled()
            viewModel.submit()
            waitForIdle()
            onNode(name).assertIsNotEnabled()
        }
    }

    private companion object {
        const val FARM = "Ferme Essai"
    }
}
