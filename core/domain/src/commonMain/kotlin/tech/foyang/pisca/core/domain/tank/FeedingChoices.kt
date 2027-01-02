package tech.foyang.pisca.core.domain.tank

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.OverReferenceSettings
import tech.foyang.pisca.core.domain.engine.meal.TankFeeding
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.model.species.MealParameters

/**
 * Ce que l'éleveur a réglé pour nourrir un bac, sans la méthode, que porte le bac (CA-29.1). Les réglages d'une méthode
 * restent quand il en change : [ownQuantities] tient chaque quantité à son heure, même une heure que [times] n'a plus. Elle
 * n'est jamais donnée à un autre repas. Tout est facultatif : une liste d'heures vide ou une
 * [table] `null` laisse l'app proposer.
 */
public data class FeedingChoices(
    val times: List<LocalTime> = emptyList(),
    val pace: FeedingPace = FeedingPace.Normal,
    val table: RationTable? = null,
    val ownPct: Double? = null,
    val ownQuantities: Map<LocalTime, FeedQuantity> = emptyMap(),
    val overReference: OverReferenceSettings = OverReferenceSettings(),
) {
    init {
        // « Ration calculée » n'exige aucun réglage : seules les valeurs saisies sont vérifiées, par le moteur lui-même.
        toFeeding(FeedingMode.Calculated, times)
    }

    /** Vrai si [mode] a tout ce qu'il lui faut. « À satiété » sans heures prend celles du pack. */
    public fun fits(mode: FeedingMode): Boolean =
        when (mode) {
            FeedingMode.Satiety, FeedingMode.Calculated -> true
            FeedingMode.OwnPercent -> ownPct != null
            FeedingMode.OwnQuantities -> times.isNotEmpty() && ownQuantities.keys.containsAll(times)
        }

    /** Les réglages que lit le plan de repas. « À satiété » sans heures suit le préréglage du pack (CA-20b.2). */
    public fun feeding(
        mode: FeedingMode,
        meals: MealParameters,
    ): TankFeeding = toFeeding(mode, if (mode == FeedingMode.Satiety) times.ifEmpty { meals.defaultPreset.times } else times)

    private fun toFeeding(
        mode: FeedingMode,
        times: List<LocalTime>,
    ): TankFeeding {
        // Sans choix, la table que propose le moteur : elle n'est écrite nulle part, donc elle peut changer.
        val quantities = if (ownQuantities.keys.containsAll(times)) times.map { ownQuantities.getValue(it) } else emptyList()
        val proposed = TankFeeding(mode, times, pace, ownPct = ownPct, ownQuantities = quantities)
        return if (table == null) proposed else proposed.copy(table = table)
    }
}
