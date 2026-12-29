package tech.foyang.pisca.core.designsystem.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** L'en-tête d'eau (ADR-016) : le haut et le bas de l'eau, ce qu'on y écrit, ses silures et ses rais de lumière. */
@Immutable
public data class PiscaHeaderColors(
    val top: Color,
    val bottom: Color,
    val content: Color,
    val fish: Color,
    val light: Color,
)
