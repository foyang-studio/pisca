package tech.foyang.pisca.android

import android.os.Looper
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import org.robolectric.Shadows.shadowOf

/** L'app entière, de l'ouverture à Aujourd'hui avec un bac de 4 000 L, puis d'une destination à l'autre. */
internal class FarmWalk(
    private val rule: ComposeTestRule,
) {
    fun toToday() {
        rule.mainClock.autoAdvance = false
        waitFor(hasContentDescription(OPENING))
        rule.onNode(hasContentDescription(OPENING)).performClick()
        waitUntil { count(hasContentDescription(OPENING)) == 0 }
        rule.mainClock.autoAdvance = true
        waitFor(hasText("Continuer"))
        WelcomeWalk.toTank(rule)
        waitFor(hasText("Je connais le volume"))
        rule.onNode(hasText("Je connais le volume")).performScrollTo().performClick()
        val volume = hasText("Volume (litres)") and hasSetTextAction()
        waitFor(volume)
        rule.onNode(volume).performScrollTo().performTextInput("4000")
        waitFor(hasText("4000"))
        WelcomeWalk.tap(rule, WelcomeWalk.DONE)
        waitFor(title(WelcomeWalk.READY))
        rule.onNode(hasText("Commencer")).performClick()
        waitFor(title("Aujourd’hui"))
        waitFor(hasText("Bac 1"))
    }

    /** Par la barre. */
    fun select(
        name: String,
        title: String = name,
    ) {
        val tab = tab and hasText(name)
        waitFor(tab)
        rule.onNode(tab).performClick()
        waitFor(title(title))
    }

    fun tabs(): Int = count(tab)

    fun title(text: String): SemanticsMatcher = isHeading() and hasText(text)

    fun tap(text: String) {
        val target = hasText(text) and hasClickAction()
        waitFor(target)
        press(target)
    }

    /** Fait défiler jusqu'à [target] s'il le faut, puis le touche. */
    fun press(target: SemanticsMatcher) {
        if (count(target and hasAnyAncestor(hasScrollAction())) > 0) rule.onNode(target).performScrollTo()
        rule.onNode(target).performClick()
    }

    /** Une rubrique de Ma ferme. Sur une petite fenêtre, elle est derrière la barre : on fait défiler jusqu'au bout. */
    fun tapRow(text: String) {
        val row = hasText(text) and hasClickAction()
        waitFor(row)
        rule.onNode(hasScrollAction() and hasAnyDescendant(row)).performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, FAR) }
        settle()
        rule.onNode(row).performClick()
    }

    fun waitFor(matcher: SemanticsMatcher) = waitUntil(matcher.description) { count(matcher) > 0 }

    fun waitUntil(
        what: String = "",
        condition: () -> Boolean,
    ) {
        val end = System.currentTimeMillis() + TIMEOUT
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "toujours pas : $what" }
            settle(1)
        }
    }

    /** Le temps d'une animation, et de ce que la base remet au fil principal. */
    fun settle(frames: Int = FRAMES) =
        repeat(frames) {
            rule.mainClock.advanceTimeByFrame()
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(FRAME_MILLIS)
        }

    fun count(matcher: SemanticsMatcher): Int = rule.onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).size

    private val tab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private companion object {
        const val OPENING = "Pisca"
        const val TIMEOUT = 15_000L
        const val FRAME_MILLIS = 5L
        const val FRAMES = 60
        const val FAR = 10_000f
    }
}
