package tech.foyang.pisca.core.designsystem.type

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.embeddedFonts

/**
 * Une famille faite de ses instances statiques, une par graisse. Pas de police variable : Android 7
 * (API 24 et 25) ignore les réglages de variation, et tout le texte y sortirait à une seule graisse.
 */
@Composable
private fun FontFace.family(): FontFamily {
    val fonts = embeddedFonts.getValue(this).map { (weight, resource) -> Font(resource, FontWeight(weight)) }
    return remember(fonts) { FontFamily(fonts) }
}

/** Les familles de l'accord choisi. Les chiffres prennent la face que l'accord désigne. */
@Composable
internal fun rememberFontFamilies(pairing: PiscaTypePairing): PiscaFontFamilies {
    val display = pairing.display.family()
    val text = pairing.text.family()
    return remember(pairing, display, text) {
        PiscaFontFamilies(display = display, text = text, num = if (pairing.num == FontRole.Display) display else text)
    }
}

/** La famille du logotype « pısca » : Sora, quel que soit l'accord choisi (identite.md §3). */
@Composable
internal fun rememberWordmarkFamily(): FontFamily = FontFace.Sora.family()
