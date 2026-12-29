package tech.foyang.pisca.core.designsystem.color

import androidx.compose.runtime.Immutable

/**
 * Les couleurs du métier, identiques dans toutes les palettes (tokens.md §2.4). « attention » est la
 * latérite : ce qui demande ton geste. La couleur ne porte jamais seule l'information (ENF-5.6).
 */
@Immutable
public data class PiscaDomainColors(
    val money: PiscaDomainRole,
    val success: PiscaDomainRole,
    val attention: PiscaDomainRole,
    val water: PiscaWaterColors,
    val tank: PiscaTankColors,
    val tankOnWater: PiscaTankColors,
)
