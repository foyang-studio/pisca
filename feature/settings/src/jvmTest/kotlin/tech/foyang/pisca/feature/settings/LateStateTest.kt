package tech.foyang.pisca.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.launch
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
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.feature.settings.farm.FarmSettingsContent
import tech.foyang.pisca.feature.settings.welcome.ViewModelWelcomeActions
import tech.foyang.pisca.feature.settings.welcome.ViewModelWelcomeMoves
import tech.foyang.pisca.feature.settings.welcome.WelcomeContent
import tech.foyang.pisca.feature.settings.welcome.WelcomeUiState
import tech.foyang.pisca.feature.settings.welcome.WelcomeViewModel
import tech.foyang.pisca.feature.settings.welcome.newTank
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Un téléphone lent : l'état du ViewModel revient à l'écran [LATE] ms après chaque frappe, quand d'autres lettres sont déjà
 * tapées. Sur l'émulateur, « Ferme Essai » y perdait une lettre.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class LateStateTest {
    private val catalog =
        object : WelcomeCatalog {
            override suspend fun countries() = listOf(CountryChoice("CM", "XAF", "fr", "Africa/Douala", "IGS"))

            override suspend fun species() = listOf(SpeciesChoice("clarias", mapOf("fr" to "Silure"), provisional = false))
        }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() =
        WelcomeViewModel(
            catalog,
            CompleteWelcome(setup = {
                Farm(FarmId.new(), it.name, it.countryCode, it.timeZone, it.speciesId)
            }),
            WelcomeMemory.None,
        )

    /** Chaque état arrive entier et dans l'ordre, mais en retard. */
    @Composable
    private fun late(viewModel: WelcomeViewModel): WelcomeUiState {
        val state by produceState(viewModel.state.value, viewModel) {
            viewModel.state.buffer(Channel.UNLIMITED).collect { next ->
                launch {
                    delay(LATE)
                    value = next
                }
            }
        }
        return state
    }

    private fun play(
        viewModel: WelcomeViewModel,
        screen: @Composable (WelcomeUiState) -> Unit,
        test: ComposeUiTest.() -> Unit,
    ) = runDesktopComposeUiTest(width = 360, height = 1_600) {
        setContent { ScreenPreviewFrame(ScreenPreviewMode.Light) { screen(late(viewModel)) } }
        mainClock.autoAdvance = false
        settle()
        test()
        settle()
    }

    /** Au doigt : le champ est touché, puis une lettre toutes les [KEY] ms, sans attendre que l'état revienne. */
    private fun ComposeUiTest.type(
        label: String,
        text: String,
    ) {
        val field = onNode(hasText(label) and hasSetTextAction())
        field.requestFocus()
        text.forEach {
            field.performTextInput(it.toString())
            mainClock.advanceTimeBy(KEY)
        }
    }

    private fun ComposeUiTest.settle() = mainClock.advanceTimeBy(LATE * 2)

    private fun accueil(
        viewModel: WelcomeViewModel,
        test: ComposeUiTest.() -> Unit,
    ) = play(
        viewModel,
        { WelcomeContent(it, ViewModelWelcomeActions(viewModel, {}, {}), ViewModelWelcomeMoves(viewModel)) },
        test,
    )

    @Test
    fun `le nom de la ferme garde chaque lettre`() {
        val viewModel = viewModel()
        accueil(viewModel) {
            type("Nom de ta ferme", FARM)
            settle()
            onNode(hasSetTextAction()).assertTextContains(FARM)
        }
        assertEquals(FARM, viewModel.state.value.farmName)
    }

    @Test
    fun `deux mesures ecrites vite ne s'effacent pas l'une l'autre, ni le nom du bac`() {
        val viewModel = viewModel()
        viewModel.newTank("")
        accueil(viewModel) {
            type("Longueur (cm)", "437")
            type("Largeur (cm)", "212")
            type("Hauteur d’eau (cm)", "95")
            type("Nom du bac", "Bac du puits")
        }
        val tank =
            viewModel.state.value.tanks
                .single()
        assertEquals(TankShape.Rectangular(437, 212, 95), tank.shape)
        assertEquals("Bac du puits", tank.name)
    }

    /** Le volume est encore à l'écran quand la forme a déjà changé dans l'app. */
    @Test
    fun `un volume ecrit en retard ne defait pas la forme choisie`() {
        val viewModel = viewModel()
        viewModel.newTank("")
        viewModel.changeTanks { tanks -> tanks.map { it.copy(shape = TankShape.Known(0)) } }
        accueil(viewModel) {
            viewModel.changeTanks { tanks -> tanks.map { it.copy(shape = TankShape.Round(300, 100)) } }
            type("Volume (litres)", "4")
        }
        assertEquals(
            TankShape.Round(300, 100),
            viewModel.state.value.tanks
                .single()
                .shape,
        )
    }

    @Test
    fun `dans Parametres, le bac garde aussi chaque frappe`() {
        val viewModel = viewModel()
        viewModel.changeTanks { listOf(newTank("")) }
        play(viewModel, { state ->
            FarmSettingsContent(state.copy(initial = state.toDraft()), ViewModelWelcomeActions(viewModel, {}, {}), null, {})
        }) {
            type("Longueur (cm)", "437")
            type("Largeur (cm)", "212")
            type("Nom du bac", "Bac du puits")
        }
        val tank =
            viewModel.state.value.tanks
                .single()
        assertEquals(TankShape.Rectangular(437, 212, 0), tank.shape)
        assertEquals("Bac du puits", tank.name)
    }

    private companion object {
        const val FARM = "Ferme Essai"
        const val LATE = 300L
        const val KEY = 48L
    }
}
