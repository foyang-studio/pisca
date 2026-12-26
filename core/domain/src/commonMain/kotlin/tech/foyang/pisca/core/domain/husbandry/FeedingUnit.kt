package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.model.PiscaId

/**
 * L'unité de mesure de l'éleveur, au nom qu'il lui donne : bol, boîte, gobelet, seau (CA-29.3).
 *
 * @property name `null` tant qu'il n'a pas nommé la boîte de l'accueil : l'écran l'appelle alors « boîte », dans sa langue.
 * @property measuringBox la boîte de l'accueil (US-03). Son poids est aussi celui de `Farm.measuringBoxGrams`.
 * @property inUse faux quand l'éleveur ne s'en sert plus : elle garde son nom et ses poids pour les repas passés.
 */
public data class FeedingUnit(
    val id: PiscaId,
    val name: String?,
    val measuringBox: Boolean = false,
    val inUse: Boolean = true,
)
