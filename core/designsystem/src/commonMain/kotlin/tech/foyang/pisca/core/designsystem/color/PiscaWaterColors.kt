package tech.foyang.pisca.core.designsystem.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * L'eau de Pisca : elle reste de l'eau, quelle que soit la palette. [color], [band] et [deep] servent aux fourchettes et aux
 * courbes ; les autres, à l'en-tête d'eau (ADR-016).
 */
@Immutable
public data class PiscaWaterColors(
    val color: Color,
    val band: Color,
    val deep: Color,
    val headerTop: Color,
    val headerBottom: Color,
    val onHeader: Color,
    val headerFish: Color,
)
