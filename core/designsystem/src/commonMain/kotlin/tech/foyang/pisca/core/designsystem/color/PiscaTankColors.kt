package tech.foyang.pisca.core.designsystem.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Les couleurs d'un bac dessiné (ADR-016) : son bord selon la matière, puis son eau et ses silures. */
@Immutable
public data class PiscaTankColors(
    val tarp: Color,
    val concrete: Color,
    val plastic: Color,
    val pond: Color,
    val cage: Color,
    val shallow: Color,
    val depth: Color,
    val shine: Color,
    val fish: Color,
)
