package tech.foyang.pisca.core.domain.engine.meal

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import tech.foyang.pisca.core.model.species.HarvestFastParameters
import kotlin.time.DurationUnit

/**
 * Le jeûne avant une pêche (CA-24.1) : un repas à moins de `fastHoursMin` heures de la pêche est à zéro.
 *
 * Le dernier repas servi précède alors la pêche de 24 h au moins, et de 48 h au plus tant qu'un bac mange chaque
 * jour à la même heure : la fourchette du pack tient sans seconde règle. Mettre à zéro dès 48 h avant ferait jeûner
 * plus longtemps que les 48 h de la source (`harvest.fastHoursMax`).
 *
 * Sans heure de pêche, on compte depuis le début du jour, et tout le jour de la pêche est à zéro. Avec une heure,
 * les repas d'après la pêche reprennent, pour les poissons restés dans le bac.
 */
public class HarvestFast(
    private val parameters: HarvestFastParameters,
) {
    /** La pêche qui met à zéro le repas [at], la plus proche s'il y en a plusieurs ; `null` si le repas est servi. */
    public fun holding(
        at: LocalDateTime,
        harvests: List<PlannedHarvest>,
    ): PlannedHarvest? = harvests.filter { holds(at, it) }.minWithOrNull(compareBy({ it.date }, { it.time ?: START_OF_DAY }))

    private fun holds(
        at: LocalDateTime,
        harvest: PlannedHarvest,
    ): Boolean {
        val start = LocalDateTime(harvest.date, harvest.time ?: START_OF_DAY)
        // Des heures d'horloge murale : la même zone des deux côtés, sans saut d'heure.
        val hours = (start.toInstant(TimeZone.UTC) - at.toInstant(TimeZone.UTC)).toDouble(DurationUnit.HOURS)
        val over = if (harvest.time == null) at.date > harvest.date else at > start
        return !over && hours < parameters.minHours.value
    }

    private companion object {
        val START_OF_DAY = LocalTime(0, 0)
    }
}
