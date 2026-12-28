package tech.foyang.pisca.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.feature.settings.welcome.NumberField
import kotlin.test.Test
import kotlin.test.assertEquals

/** Un champ vide dit quoi écrire ; « 0 », écrit, reçoit le message de la règle (premier essai sur téléphone). */
@OptIn(ExperimentalTestApi::class)
class NumberFieldTest {
    @Test
    fun `vide, le champ dit quoi ecrire, et un zero ecrit reste ecrit et dit pourquoi il est refuse`() =
        runComposeUiTest {
            var value by mutableIntStateOf(0)
            setContent {
                PiscaTheme { NumberField(value, { value = it }, "Diamètre (cm)", REFUSED.takeIf { value <= 0 }, EMPTY) }
            }
            val field = onNode(hasSetTextAction())
            onNode(hasText(EMPTY)).assertExists()
            onNode(hasText(REFUSED)).assertDoesNotExist()

            field.performTextInput("0")
            field.assertTextContains("0")
            onNode(hasText(REFUSED)).assertExists()
            onNode(hasText(EMPTY)).assertDoesNotExist()

            field.performTextClearance()
            field.performTextInput("80")
            assertEquals(80, value)
            onNode(hasText(REFUSED)).assertDoesNotExist()

            // Une valeur venue d'ailleurs remplace ce qui était écrit.
            value = 120
            waitForIdle()
            field.assertTextContains("120")
        }

    private companion object {
        const val EMPTY = "Écris le diamètre, en cm."
        const val REFUSED = "Le diamètre doit être plus grand que 0."
    }
}
