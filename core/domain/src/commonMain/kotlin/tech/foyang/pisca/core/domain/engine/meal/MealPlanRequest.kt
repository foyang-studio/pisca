package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDate

/**
 * Ce qu'il faut pour le plan de repas d'un bac le [date] : l'effectif et le poids estimés (`null` s'ils
 * sont inconnus, CA-10.6), l'eau relevée ce jour
 * (`null` sans relevé), la température par défaut de la ferme si elle en a une, les réglages du bac, les repas déjà
 * donnés au lot, et les pêches prévues.
 *
 * [harvests] garde les pêches passées des derniers jours : la quantité d'avant une pêche n'est plus une habitude. Une
 * vente courante n'y entre pas (CA-20b.3).
 *
 * Un repas se reconnaît à son jour, son heure et son rang : l'éleveur peut déplacer ses heures dans la journée, et le même
 * horaire porter deux rangs.
 */
public data class MealPlanRequest(
    val date: LocalDate,
    val fishCount: Long?,
    val weightG: Double?,
    val feeding: TankFeeding,
    val measuredWaterTempC: Double? = null,
    val farmWaterTempC: Double? = null,
    val history: List<FedMeal> = emptyList(),
    val harvests: List<PlannedHarvest> = emptyList(),
) {
    init {
        require(
            history.distinctBy { Triple(it.date, it.time, it.slot.rank) }.size == history.size,
        ) { "un repas du plan ne se donne qu'une fois (CA-21.4)" }
    }
}
