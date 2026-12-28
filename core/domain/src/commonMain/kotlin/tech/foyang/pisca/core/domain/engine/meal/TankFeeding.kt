package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.model.species.FeedingMode

/**
 * Les réglages d'alimentation d'un bac, tous au choix de l'éleveur (US-29). Les réglages d'une méthode restent quand
 * il en change, pour les retrouver en revenant.
 *
 * [times] sont ses heures de repas, en nombre libre ; vide, l'app les propose d'après le poids (`nb_repas(W)`,
 * CA-20.5). [pace] ne vaut qu'en « Ration calculée ». [table] est la table de la ration calculée ; à satiété, elle
 * donne aussi la première proposition. La référence de la carte, elle, n'en dépend pas ([MealPlan.referenceG]).
 */
public data class TankFeeding(
    val mode: FeedingMode,
    val times: List<LocalTime> = emptyList(),
    val pace: FeedingPace = FeedingPace.Normal,
    val table: RationTable = RationTable.Proposed,
    /** « Mon pourcentage » : le % du poids total du bac, par jour. */
    val ownPct: Double? = null,
    /** « Mes quantités » : une par heure de [times], dans l'ordre. */
    val ownQuantities: List<FeedQuantity> = emptyList(),
) {
    init {
        require(times.zipWithNext().all { (a, b) -> a < b }) { "heures de repas croissantes et distinctes attendues" }
        require(mode != FeedingMode.Satiety || times.isNotEmpty()) { "« À satiété » : au moins une heure de repas attendue" }
        require(ownPct == null || (ownPct > 0 && ownPct <= PERCENT)) { "« Mon pourcentage » : entre 0 et 100 % attendu" }
        require(mode != FeedingMode.OwnPercent || ownPct != null) { "« Mon pourcentage » : pourcentage attendu" }
        require(mode != FeedingMode.OwnQuantities || (times.isNotEmpty() && ownQuantities.size == times.size)) {
            "« Mes quantités » : une quantité par heure de repas attendue"
        }
    }

    private companion object {
        const val PERCENT = 100
    }
}
