package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.model.species.FeedingMode

/**
 * Les réglages d'alimentation d'un bac (CA-20.5, CA-20b.1, CA-23.1).
 * [satietyTimes] sont les horaires de l'éleveuse en mode « À satiété ». [calculatedTimes] remplace les heures par
 * défaut du pack, par nombre de repas : quand le poids change ce nombre, les heures choisies pour l'autre attendent.
 */
public data class TankFeeding(
    val mode: FeedingMode,
    val pace: FeedingPace = FeedingPace.Normal,
    val satietyTimes: List<LocalTime> = emptyList(),
    val calculatedTimes: Map<Int, List<LocalTime>> = emptyMap(),
) {
    init {
        require(mode != FeedingMode.Satiety || satietyTimes.isNotEmpty()) { "« À satiété » : au moins une heure de repas attendue" }
        require(satietyTimes.distinct().size == satietyTimes.size) { "« À satiété » : heures en double" }
        require(calculatedTimes.all { (meals, times) -> times.distinct().size == meals && times.size == meals }) {
            "autant d'heures distinctes que de repas attendues"
        }
    }
}
