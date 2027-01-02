package tech.foyang.pisca.feature.today

import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity

/**
 * Ce que l'éleveur est en train de faire sur sa journée, pas encore enregistré.
 *
 * @property adjusted les quantités corrigées avec « − ½ » et « + ½ », avant « Nourri ».
 * @property saving les repas dits donnés dont l'écriture n'est pas encore relue : leur bouton attend.
 * @property opened le repas dont le détail est ouvert.
 */
public data class DayEntry(
    val adjusted: Map<MealKey, FeedQuantity> = emptyMap(),
    val saving: Set<MealKey> = emptySet(),
    val opened: MealKey? = null,
    val notice: DayNotice? = null,
)
