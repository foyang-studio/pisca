package tech.foyang.pisca.core.domain.husbandry

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.TankId

/**
 * L'en-tête d'un lot (US-11, CA-10.1). Seuls le bac et la date sont obligatoires : une valeur absente est `null`,
 * jamais zéro ni une valeur du pack.
 *
 * @property stockedCount le nombre de départ ; facultatif (CA-10.6).
 * @property stockedWeightG le poids moyen d'un alevin.
 * @property unitPrice le prix d'un animal à l'achat.
 * @property targetWeightG le poids de vente visé.
 */
public data class BatchDraft(
    val tankId: TankId,
    val stockedOn: LocalDate,
    val stockedCount: Long? = null,
    val stockedWeightG: Long? = null,
    val unitPrice: Money? = null,
    val targetWeightG: Long? = null,
) {
    init {
        require(stockedCount == null || stockedCount > 0) { "nombre de départ positif attendu : $stockedCount" }
        require(stockedWeightG == null || stockedWeightG > 0) { "poids d'alevin positif attendu : $stockedWeightG" }
        require(unitPrice == null || !unitPrice.isNegative) { "prix d'un animal négatif" }
        require(targetWeightG == null || targetWeightG > 0) { "poids visé positif attendu : $targetWeightG" }
    }
}
