package tech.foyang.pisca.core.designsystem.components

import androidx.compose.animation.Animatable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import tech.foyang.pisca.core.designsystem.PiscaTheme

/**
 * Le fond d'un réglage ouvert par la recherche (composants.md §9, CA-04.2) : deux pulsations de
 * `primaryContainer`, puis la couleur reste. Pas le tertiaire : rouille en sombre, il se lirait comme
 * une alerte. En mouvement réduit, la couleur s'allume sans pulser.
 * Inactif, le fond est transparent.
 */
@Composable
public fun settingHighlightColor(active: Boolean): Color {
    val lit = MaterialTheme.colorScheme.primaryContainer
    val motion = PiscaTheme.motion
    val color = remember { Animatable(Color.Transparent) }
    LaunchedEffect(active, lit, motion.reduced) {
        if (!active) {
            color.snapTo(Color.Transparent)
        } else if (motion.reduced) {
            color.snapTo(lit)
        } else {
            repeat(PULSES) {
                color.animateTo(lit, motion.defaultEffects())
                color.animateTo(Color.Transparent, motion.defaultEffects())
            }
            color.animateTo(lit, motion.defaultEffects())
        }
    }
    return color.value
}

/** Deux pulsations avant que la couleur reste (composants.md §9). */
private const val PULSES = 2
