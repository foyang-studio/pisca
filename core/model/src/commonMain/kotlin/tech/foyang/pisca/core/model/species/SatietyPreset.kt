package tech.foyang.pisca.core.model.species

import kotlinx.datetime.LocalTime

/** Des horaires « À satiété » préréglés (`meals.satietySchedulePresets`, CA-20b.2) : « toutes les 4 h de 7 h à 19 h ». */
public data class SatietyPreset(
    val id: String,
    val times: List<LocalTime>,
) {
    init {
        require(times.isNotEmpty() && times.zipWithNext().all { (a, b) -> a < b }) { "$id : heures croissantes attendues" }
    }
}
