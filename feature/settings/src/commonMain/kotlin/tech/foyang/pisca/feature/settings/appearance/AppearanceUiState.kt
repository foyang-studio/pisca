package tech.foyang.pisca.feature.settings.appearance

import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.model.ThemeMode

/** Ce qu'affiche la rubrique Apparence, déjà confronté aux palettes et aux accords livrés. */
public data class AppearanceUiState(
    val theme: ThemeMode,
    val palette: PiscaPalette,
    val typePairing: PiscaTypePairing,
    val textScalePercent: Int,
)
