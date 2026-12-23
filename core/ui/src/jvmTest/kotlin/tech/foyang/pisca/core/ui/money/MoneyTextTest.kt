package tech.foyang.pisca.core.ui.money

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.Money
import kotlin.test.Test

/** Ce que TalkBack lit : les montants en toutes lettres (chiffres sans séparateur), le signe en mot. */
@OptIn(ExperimentalTestApi::class)
class MoneyTextTest {
    @Test
    fun `un montant se lit avec le nom de sa devise`() =
        runDesktopComposeUiTest {
            setContent { PiscaTheme { MoneyText(Money(194_000, CurrencyCode.XAF)) } }
            onNodeWithContentDescription("194000 francs CFA").assertExists()
        }

    @Test
    fun `une perte se lit « moins »`() =
        runDesktopComposeUiTest {
            setContent { PiscaTheme { MoneyText(Money(-12_300, CurrencyCode.XAF)) } }
            onNodeWithContentDescription("moins 12300 francs CFA").assertExists()
        }

    @Test
    fun `une fourchette se lit avec ses bornes et sa base`() =
        runDesktopComposeUiTest {
            setContent {
                PiscaTheme {
                    EstimateText(
                        Estimate(value = 235, low = 230, high = 241),
                        basis = "d'après la pesée du 2 décembre",
                    )
                }
            }
            onNodeWithContentDescription("Environ 235, entre 230 et 241, d'après la pesée du 2 décembre").assertExists()
        }

    @Test
    fun `une jauge en perte dit la perte`() =
        runDesktopComposeUiTest {
            setContent {
                PiscaTheme {
                    CostOfKg(
                        cost = Money(2_300, CurrencyCode.XAF),
                        price = Money(2_000, CurrencyCode.XAF),
                        margin = Money(-300, CurrencyCode.XAF),
                    )
                }
            }
            onNodeWithContentDescription(
                "Coût 2300 francs CFA le kilo, prix 2000 francs CFA, perte de 300 francs CFA",
                substring = true,
            ).assertExists()
        }

    @Test
    fun `sans prix de vente, la jauge montre le coût seul au lieu de tomber`() =
        runDesktopComposeUiTest {
            setContent { PiscaTheme { CostOfKg(cost = Money(1_080, CurrencyCode.XAF), price = Money(0, CurrencyCode.XAF), margin = null) } }
            onNodeWithContentDescription("Coût 1080 francs CFA le kilo, prix de vente non renseigné").assertExists()
        }

    @Test
    fun `une fourchette de largeur nulle se lit comme un chiffre simple`() =
        runDesktopComposeUiTest {
            setContent { PiscaTheme { EstimateText(Estimate(value = 235, low = 235, high = 235), basis = "d'après le comptage") } }
            onNodeWithContentDescription("235, d'après le comptage").assertExists()
        }
}
