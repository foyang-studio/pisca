package tech.foyang.pisca.core.domain.husbandry

/**
 * Les totaux d'un lot, tenus à jour à chaque écriture et reconstructibles depuis les événements (ADR-006 §1). L'effectif
 * n'y est pas : il dépend du jour où on le lit ([ReadBatchStock]).
 *
 * @property salesWithoutCount les ventes connues en kg seulement, absentes de [sold].
 * @property mealsWithoutGrams les repas en unités sans poids connu, absents de [fedG] : tant qu'il en reste, [fedG] est
 *   un minimum.
 */
public data class BatchTotals(
    val deaths: Long = 0,
    val sold: Long = 0,
    val salesWithoutCount: Long = 0,
    val fedG: Long = 0,
    val mealsWithoutGrams: Long = 0,
)
