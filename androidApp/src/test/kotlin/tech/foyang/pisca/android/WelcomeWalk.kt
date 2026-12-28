package tech.foyang.pisca.android

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.performClick

/** Les étapes de l'accueil, touchées comme sur le téléphone, jusqu'à son dernier écran. */
internal object WelcomeWalk {
    const val DONE = "Garder ce bac"
    const val READY = "Ta ferme est prête"
    const val FIRST_TANK = "Ton premier bac"

    /** Du premier écran à celui du bac. */
    fun toTank(rule: ComposeTestRule) {
        tap(rule, "Continuer")
        tap(rule, "Pas encore")
    }

    fun tap(
        rule: ComposeTestRule,
        text: String,
    ) {
        rule.onNode(hasText(text) and hasClickAction()).performClick()
    }
}
