package tech.foyang.pisca.core.domain.welcome

import tech.foyang.pisca.core.domain.tank.TankDraft

/**
 * Les réponses de l'accueil (CA-01.1), complètes. Le pays, la devise et le fuseau viennent du pack
 * pays ; l'espèce, du pack espèce. Le nom est facultatif : il n'a pas de réponse par défaut.
 */
public data class FarmDraft(
    val name: String?,
    val countryCode: String,
    val timeZone: String,
    val speciesId: String,
    val cycleStarted: Boolean,
    val measuringBoxGrams: Int?,
    val tanks: List<TankDraft>,
)
