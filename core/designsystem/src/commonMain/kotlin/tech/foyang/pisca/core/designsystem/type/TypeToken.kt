package tech.foyang.pisca.core.designsystem.type

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Un style de l'échelle : face, graisse, taille et interligne (sp), interlettrage (sp), chiffres tabulaires.
 * Un chiffre de la face des titres passe par la face des chiffres de l'accord : Fraunces, par exemple, n'a pas
 * de chiffres tabulaires, et l'accord Chaleureux écrit donc ses montants en Figtree.
 */
internal class TypeToken(
    val font: FontRole,
    val weight: Int,
    val size: Int,
    val line: Int,
    val tracking: Float,
    val tabular: Boolean,
) {
    /** [scale] : taille du texte de l'app. La taille système s'applique ensuite, par la densité de la plateforme. */
    fun toTextStyle(
        families: PiscaFontFamilies,
        scale: Float,
    ): TextStyle =
        TextStyle(
            fontFamily =
                when {
                    font == FontRole.Text -> families.text
                    tabular -> families.num
                    else -> families.display
                },
            fontWeight = FontWeight(weight),
            fontSize = (size * scale).sp,
            lineHeight = (line * scale).sp,
            letterSpacing = (tracking * scale).sp,
            fontFeatureSettings = if (tabular) TABULAR_FIGURES else null,
        )

    private companion object {
        /** OpenType « tnum » : les chiffres ont tous la même chasse, les colonnes de montants s'alignent. */
        const val TABULAR_FIGURES = "tnum"
    }
}
