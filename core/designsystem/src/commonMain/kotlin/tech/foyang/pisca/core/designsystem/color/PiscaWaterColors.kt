package tech.foyang.pisca.core.designsystem.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * L'eau des données : fourchettes et courbes. Une mesure garde sa couleur dans toutes les palettes. L'eau du décor, elle,
 * suit la palette : voir [PiscaSceneryColors].
 */
@Immutable
public data class PiscaWaterColors(
    val color: Color,
    val band: Color,
    val deep: Color,
)
