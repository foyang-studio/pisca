package tech.foyang.pisca.android

import android.os.Looper
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * L'activité recréée (rotation, clair/sombre, taille de police) garde l'app entière : un seul graphe et un
 * seul stockage par processus, la pile de navigation, la saisie en cours, et l'ouverture déjà jouée ne se
 * rejoue pas. Vrai `PiscaApplication`, vraie base et vrai DataStore, sans doublure.
 */
@RunWith(RobolectricTestRunner::class)
class RecreationTest {
    @get:Rule(order = 0)
    val reset = MainThreadWatchReset()

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    /** L'ouverture redessine à chaque image : l'app n'est jamais « au repos », le test avance alors l'horloge lui-même. */
    @Before
    fun driveTheClock() {
        rule.mainClock.autoAdvance = false
        passOpening()
        rule.mainClock.autoAdvance = true
    }

    @Test
    fun `Apparence survit a la recreation, sans rejouer l'ouverture`() {
        openAppearance()

        recreate()

        waitFor(title(APPEARANCE))
        // Assez d'images pour que l'ouverture, si elle devait se rejouer, soit à l'écran.
        repeat(FRAMES) {
            pump()
            assertEquals("L'ouverture se rejoue", 0, count(hasContentDescription(OPENING)))
        }
        assertEquals(1, count(title(APPEARANCE)))
        // Le stockage recréé répond encore : un second DataStore sur le même fichier planterait ici.
        rule.onNode(hasText(DARK) and hasClickAction()).performScrollTo().performClick()
        waitFor(title(APPEARANCE))
    }

    @Test
    fun `l'accueil commence avant la recreation finit apres, sur Aujourd'hui`() {
        describeTank()

        recreate()

        // L'étape et la saisie sont là toutes les deux.
        waitFor(hasText("4000"))
        rule.onNode(hasText(VOLUME) and hasSetTextAction()).assertTextContains("4000")
        // Le temps de lire le stockage après la recréation : une seconde base, ouverte à ce moment-là, a alors
        // déjà lu « aucune ferme », et ne verra pas l'écriture de la première.
        settle()
        submit()
        waitFor(title(TODAY))
        // Le bac montré est celui de la base, pas un exemple (R8).
        waitFor(hasText(TANK_NAME) and hasText(TANK_VOLUME, substring = true))
    }

    @Test
    fun `le retour du telephone remonte les questions de l'accueil sans rien perdre`() {
        describeTank()
        back()
        waitFor(hasText("Pas encore"))
        back()
        waitFor(title(WELCOME))
        assertFalse("L'app s'est fermée", rule.activity.isFinishing)
        WelcomeWalk.tap(rule, NEXT)
        waitFor(hasText("Pas encore"))
        WelcomeWalk.tap(rule, "Pas encore")
        waitFor(hasText("4000"))
    }

    @Test
    fun `la Recherche rouverte repart d'un champ vide`() {
        openSearch()
        rule.onNode(searchField()).performTextInput("zzzz")
        waitFor(hasText("zzzz") and hasSetTextAction())
        rule.onNode(hasContentDescription(BACK)).performClick()
        waitUntil("la recherche reste ouverte") { count(title(SEARCH)) == 0 }
        openSearch()
        assertEquals("La saisie d'avant est restée", 0, count(hasText("zzzz") and hasSetTextAction()))
    }

    @Test
    fun `une correction dans Parametres se lit sur Aujourd'hui, et survit a la recreation`() {
        describeTank()
        submit()
        waitFor(title(TODAY))
        openFarmDestination()
        waitFor(title(SETTINGS))
        rule.onNode(hasText(FARM) and hasClickAction()).performClick()
        waitFor(hasText(FARM_NAME) and hasSetTextAction())
        rule.onNode(hasText(FARM_NAME) and hasSetTextAction()).performTextInput("Ferme du puits")
        waitFor(hasText("Ferme du puits"))

        // La saisie en attente survit à la recréation, et le retour demande avant de la perdre.
        recreate()
        waitFor(hasText("Ferme du puits"))
        rule.onNode(hasContentDescription(BACK)).performClick()
        waitFor(hasText(LEAVE))
        rule.onNode(hasText(STAY)).performClick()
        waitUntil("la question reste à l'écran") { count(hasText(LEAVE)) == 0 }
        rule.onNode(hasText(SAVE)).performScrollTo().performClick()
        waitFor(hasText(SAVED))

        rule.onNode(hasContentDescription(BACK)).performClick()
        waitFor(title(SETTINGS))
        back()
        waitFor(title(TODAY))
        waitFor(hasText("Ferme du puits"))
        recreate()
        waitFor(title(TODAY))
        waitFor(hasText("Ferme du puits"))
    }

    @Test
    fun `quitter sans enregistrer sort de l'ecran, et la recherche ne perd plus la saisie sans demander`() {
        describeTank()
        submit()
        waitFor(title(TODAY))
        editFarmName("Nom abandonné")

        // Ma ferme, ouvert depuis la recherche, fermerait Ferme : la question est posée, et rester garde la saisie.
        openSettingsFromSearch()
        waitFor(hasText(LEAVE))
        rule.onNode(hasText(STAY)).performClick()
        waitFor(hasText("Nom abandonné"))

        // La même chose, puis quitter : Ma ferme s'ouvre, et le nom n'a pas changé.
        openSettingsFromSearch()
        waitFor(hasText(LEAVE))
        rule.onNode(hasText(QUIT)).performClick()
        waitFor(title(SETTINGS))
        assertEquals(0, count(hasText(LEAVE)))

        // Par le retour aussi, on sort vraiment.
        back()
        waitFor(title(TODAY))
        assertEquals(0, count(hasText("Nom abandonné")))
        editFarmName("Autre abandon")
        rule.onNode(hasContentDescription(BACK)).performClick()
        waitFor(hasText(LEAVE))
        rule.onNode(hasText(QUIT)).performClick()
        waitFor(title(SETTINGS))
    }

    /** Ma ferme est une autre destination : la recherche qui y a mené reste ouverte derrière, avec sa saisie. */
    @Test
    fun `le retour de Ma ferme retrouve la recherche, meme apres une recreation, puis Aujourd'hui`() {
        describeTank()
        submit()
        waitFor(title(TODAY))
        openSettingsFromSearch()
        waitFor(title(SETTINGS))
        recreate()
        waitFor(title(SETTINGS))
        back()
        waitFor(hasText(SETTINGS_QUERY) and hasSetTextAction())
        back()
        waitFor(title(TODAY))
        assertFalse("L'app s'est fermée", rule.activity.isFinishing)
    }

    /** Depuis Aujourd'hui : un nouveau nom dans la rubrique Ferme, pas encore enregistré. */
    private fun editFarmName(name: String) {
        openFarmDestination()
        waitFor(title(SETTINGS))
        rule.onNode(hasText(FARM) and hasClickAction()).performClick()
        waitFor(hasText(FARM_NAME) and hasSetTextAction())
        rule.onNode(hasText(FARM_NAME) and hasSetTextAction()).performTextInput(name)
        waitFor(hasText(name))
    }

    /** Par la barre, dont l'onglet porte le même nom que l'écran. */
    private fun openFarmDestination() {
        val tab = hasText(SETTINGS) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        waitFor(tab)
        rule.onNode(tab).performClick()
    }

    private fun openSettingsFromSearch() {
        rule.onNode(hasContentDescription(SEARCH) and hasClickAction()).performClick()
        waitFor(searchField())
        rule.onNode(searchField()).performTextInput(SETTINGS_QUERY)
        val result = hasText(SETTINGS) and hasClickAction() and hasText(SETTINGS_DETAIL)
        waitFor(result)
        rule.onNode(result).performClick()
    }

    /** Un bac de 4 000 L sur l'accueil, pas encore enregistré. */
    private fun describeTank() {
        waitFor(title(WELCOME))
        waitFor(hasText(NEXT))
        WelcomeWalk.toTank(rule)
        waitFor(hasText(KNOWN_VOLUME))
        rule.onNode(hasText(KNOWN_VOLUME)).performScrollTo().performClick()
        waitFor(hasText(VOLUME) and hasSetTextAction())
        rule.onNode(hasText(VOLUME) and hasSetTextAction()).performScrollTo().performTextInput("4000")
        waitFor(hasText("4000"))
    }

    /** Le bac est gardé, puis la ferme créée. */
    private fun submit() {
        WelcomeWalk.tap(rule, WelcomeWalk.DONE)
        waitFor(title(WelcomeWalk.READY))
        rule.onNode(hasText(SUBMIT)).performClick()
    }

    /** Le bouton ou le geste de retour d'Android. */
    private fun back() = rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }

    private fun openAppearance() {
        openSearch()
        rule.onNode(searchField()).performTextInput("sombre")
        waitFor(hasText(THEME_RESULT))
        rule.onNode(hasText(THEME_RESULT)).performClick()
        waitFor(title(APPEARANCE))
    }

    private fun openSearch() {
        waitFor(title(WELCOME))
        rule.onNode(hasContentDescription(SEARCH) and hasClickAction()).performClick()
        waitFor(searchField())
    }

    private fun searchField(): SemanticsMatcher = hasSetTextAction() and hasText(SEARCH)

    private fun recreate() = rule.activityRule.scenario.recreate()

    /** L'ouverture joue en temps réel ; un toucher la raccourcit. */
    private fun passOpening() {
        waitFor(hasContentDescription(OPENING))
        rule.onNode(hasContentDescription(OPENING)).performClick()
        waitUntil("l'ouverture reste à l'écran") { count(hasContentDescription(OPENING)) == 0 }
    }

    private fun waitFor(matcher: SemanticsMatcher) = waitUntil("absent : ${matcher.description}") { count(matcher) > 0 }

    private fun waitUntil(
        failure: String,
        condition: () -> Boolean,
    ) {
        val end = System.currentTimeMillis() + TIMEOUT
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "$failure ; à l'écran : ${visible()}" }
            pump()
        }
    }

    private fun settle() {
        val end = System.currentTimeMillis() + SETTLE_MILLIS
        while (System.currentTimeMillis() < end) pump()
    }

    /** Les textes à l'écran, pour qu'un échec dise où l'app en était. */
    private fun visible(): List<String> =
        rule
            .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text))
            .fetchSemanticsNodes(atLeastOneRootRequired = false)
            .flatMap { node -> node.config[SemanticsProperties.Text].map { it.text } }

    /** Une image, puis ce que la base et le DataStore ont remis au fil principal. */
    private fun pump() {
        rule.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idle()
        Thread.sleep(FRAME_MILLIS)
    }

    private fun count(matcher: SemanticsMatcher): Int = rule.onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).size

    private fun title(text: String): SemanticsMatcher = isHeading() and hasText(text)

    private companion object {
        const val TIMEOUT = 15_000L
        const val FRAME_MILLIS = 5L
        const val FRAMES = 60
        const val SETTLE_MILLIS = 2_000L
        const val OPENING = "Pisca"
        const val SEARCH = "Recherche"
        const val THEME_RESULT = "Thème clair ou sombre"
        const val APPEARANCE = "Apparence"
        const val DARK = "Sombre"
        const val WELCOME = "Bienvenue"
        const val NEXT = "Continuer"
        const val KNOWN_VOLUME = "Je connais le volume"
        const val VOLUME = "Volume (litres)"
        const val SUBMIT = "Commencer"
        const val TODAY = "Aujourd’hui"
        const val TANK_NAME = "Bac 1"
        const val TANK_VOLUME = "000 L d’eau"
        const val BACK = "Retour"
        const val SETTINGS = "Ma ferme"
        const val FARM = "Ferme"
        const val FARM_NAME = "Nom de ta ferme"
        const val SAVE = "Enregistrer"
        const val SAVED = "C’est enregistré."
        const val LEAVE = "Quitter sans enregistrer ?"
        const val STAY = "Rester"
        const val QUIT = "Quitter"
        const val SETTINGS_QUERY = "paramètres"
        const val SETTINGS_DETAIL = "Ferme et apparence"
    }
}
