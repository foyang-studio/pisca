package tech.foyang.pisca.feature.settings

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.feature.settings.welcome.WelcomeScreen
import tech.foyang.pisca.feature.settings.welcome.WelcomeViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * L'accueil joué du premier au dernier écran, sur un petit téléphone. Chaque cible touchée doit déjà être visible : aucun
 * défilement n'est permis, et les gestes sont comptés (US-01).
 */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class WelcomeFlowTest {
    private val saved = mutableListOf<FarmDraft>()
    private val catalog =
        object : WelcomeCatalog {
            override suspend fun countries() = listOf(CountryChoice("CM", "XAF", "fr", "Africa/Douala", "IGS"))

            override suspend fun species() = listOf(SpeciesChoice("clarias", mapOf("fr" to "Silure"), provisional = false))
        }
    private var gestures = 0
    private var available by mutableStateOf(640.dp)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun play(test: ComposeUiTest.() -> Unit) =
        runDesktopComposeUiTest(width = 360, height = 640) {
            val viewModel =
                WelcomeViewModel(
                    catalog,
                    CompleteWelcome(setup = {
                        saved += it
                        Farm(FarmId.new(), it.name, it.countryCode, it.timeZone, it.speciesId)
                    }),
                    WelcomeMemory.None,
                )
            setContent { ScreenPreviewFrame(ScreenPreviewMode.Light) { WelcomeScreen(viewModel, {}, {}, Modifier.height(available)) } }
            test()
        }

    /** Le clavier s'ouvre sur un téléphone couché : l'en-tête et le bouton se mettent à défiler, la saisie continue. */
    @Test
    fun `quand la place disparait, le champ garde la main et reste visible`() =
        play {
            tap(button("Continuer"))
            tap(button("Pas encore"))
            tap(field("Hauteur d’eau (cm)"))
            onNode(field("Hauteur d’eau (cm)")).performTextInput("9")
            available = 200.dp
            waitForIdle()
            onNode(field("Hauteur d’eau (cm)")).assertIsFocused().assertIsDisplayed().performTextInput("5")
            available = 640.dp
            waitForIdle()
            onNode(field("Hauteur d’eau (cm)")).assertIsFocused().assertTextContains("95")
        }

    private fun ComposeUiTest.tap(matcher: SemanticsMatcher) {
        onNode(matcher).assertIsDisplayed().performClick()
        gestures++
        waitForIdle()
    }

    private fun button(text: String) = hasText(text) and hasClickAction()

    private fun field(label: String) = hasText(label) and hasSetTextAction()

    @Test
    fun `au clavier, un bac exact en sept gestes sans defiler`() =
        play {
            tap(button("Continuer"))
            tap(button("Pas encore"))
            tap(field("Longueur (cm)"))
            onNode(field("Longueur (cm)")).performTextInput("437")
            onNode(field("Longueur (cm)")).performImeAction()
            onNode(field("Largeur (cm)")).performTextInput("212")
            onNode(field("Largeur (cm)")).performImeAction()
            onNode(field("Hauteur d’eau (cm)")).performTextInput("95")
            gestures += 2
            tap(button("Garder ce bac"))
            tap(button("Commencer"))

            val tank = TankDraft("Bac 1", TankType.Tarp, TankShape.Rectangular(437, 212, 95))
            assertEquals(listOf(listOf(tank)), saved.map { it.tanks })
            assertEquals(7, gestures)
        }

    @Test
    fun `aux curseurs, le bac prend forme sans clavier, en sept gestes`() =
        play {
            tap(button("Continuer"))
            tap(button("Oui, il a commencé"))
            for (name in listOf("Longueur (cm)", "Largeur (cm)", "Hauteur d’eau (cm)")) {
                val slider = hasContentDescription(name) and SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)
                onNode(slider).assertIsDisplayed().performTouchInput {
                    // La zone lue par TalkBack dépasse le curseur de 10 dp à gauche : la poignée, à zéro, est juste après.
                    down(Offset(HANDLE.toPx(), centerY))
                    repeat(DRAG_STEPS) { moveBy(Offset(width / 2f / DRAG_STEPS, 0f)) }
                    up()
                }
                gestures++
                waitForIdle()
            }
            tap(button("Garder ce bac"))
            tap(button("Commencer"))

            val draft = saved.single()
            val shape = draft.tanks.single().shape as TankShape.Rectangular
            assertTrue(draft.cycleStarted)
            assertTrue(shape.lengthCm in 200..600 && shape.waterDepthCm in 40..120, "$shape")
            assertEquals(7, gestures)
        }

    @Test
    fun `un bac sans dimensions ne passe pas, et l'ecran dit quoi ecrire`() =
        play {
            tap(button("Continuer"))
            tap(button("Pas encore"))
            tap(button("Garder ce bac"))
            onNode(hasText("Écris la longueur, en cm.")).assertIsDisplayed()
            onNode(hasContentDescription("Retour")).performClick()
            onNode(button("Oui, il a commencé")).assertIsDisplayed()
            assertTrue(saved.isEmpty())
        }

    private companion object {
        const val DRAG_STEPS = 40
        val HANDLE = 12.dp
    }
}
