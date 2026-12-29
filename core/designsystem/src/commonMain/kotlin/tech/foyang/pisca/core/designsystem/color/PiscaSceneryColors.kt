package tech.foyang.pisca.core.designsystem.color

import androidx.compose.runtime.Immutable

/**
 * Le décor (ADR-016) : l'en-tête d'eau et les bacs dessinés. Il suit la palette choisie, à la différence des couleurs du
 * métier ([PiscaDomainColors]), qui portent un sens et ne changent jamais.
 */
@Immutable
public data class PiscaSceneryColors(
    val header: PiscaHeaderColors,
    val tank: PiscaTankColors,
    val tankOnWater: PiscaTankColors,
)
