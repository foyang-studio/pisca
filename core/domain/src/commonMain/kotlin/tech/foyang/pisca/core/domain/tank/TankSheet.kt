package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent

/**
 * Ce que montre la fiche d'un bac.
 *
 * @property events ce qui est arrivé au lot en cours, le plus récent d'abord, sans ce qui a été annulé.
 * @property unitNames le nom des unités de mesure par identifiant ; `null` pour la boîte que l'éleveur n'a pas nommée.
 */
public data class TankSheet(
    val overview: TankOverview,
    val feeding: FeedingChoices,
    val events: List<HusbandryEvent>,
    val unitNames: Map<String, String?>,
)
