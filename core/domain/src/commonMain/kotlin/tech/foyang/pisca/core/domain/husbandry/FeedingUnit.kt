package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.model.PiscaId

/** L'unité de mesure de l'éleveur, au nom qu'il lui donne : bol, boîte, gobelet, seau (CA-29.3). */
public data class FeedingUnit(
    val id: PiscaId,
    val name: String,
)
