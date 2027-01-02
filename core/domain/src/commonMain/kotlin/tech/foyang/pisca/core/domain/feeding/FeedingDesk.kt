package tech.foyang.pisca.core.domain.feeding

import kotlinx.datetime.LocalTime
import tech.foyang.pisca.core.domain.engine.meal.AdviceStep
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealTimes
import tech.foyang.pisca.core.domain.engine.meal.MethodAdvisor
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.model.species.MealParameters
import kotlin.math.roundToLong
import kotlin.time.Duration

/**
 * Le réglage de la méthode d'un bac (US-29) : ce que l'app propose, ce que l'éleveur change, et ce qui s'enregistre.
 *
 * @property units les unités de l'éleveur encore en service, et celle de ses quantités déjà enregistrées.
 */
public class FeedingDesk(
    public val overview: TankOverview,
    private val meals: MealParameters,
    private val saved: FeedingChoices,
    units: List<FeedingUnit>,
) {
    private val savedUnit = (saved.ownQuantities.values.firstOrNull() as? FeedQuantity.Units)?.unitId

    public val units: List<FeedingUnit> = units.filter { it.inUse || it.id.value == savedUnit }

    /** Vrai tant que l'éleveur n'a rien choisi : ce qui est montré est une proposition. */
    public val proposed: Boolean = saved == FeedingChoices() && overview.tank.feedingMode == meals.defaultMode.value

    /** Les heures que l'app propose à qui veut les siennes. */
    public val usualTimes: List<LocalTime> = meals.defaultPreset.times

    /** Le plus petit intervalle du remplissage de la journée, en minutes. */
    public val minIntervalMinutes: Int = meals.minIntervalMinutes.value

    public val start: FeedingEntry =
        FeedingEntry(
            mode = overview.tank.feedingMode,
            meals = saved.times.map { MealEntry(it, savedAmount(it)) },
            unitId = if (saved.ownQuantities.isEmpty()) units.find { it.inUse && it.measuringBox }?.id?.value else savedUnit,
            percentHundredths = saved.ownPct?.let { (it * HUNDREDTHS).roundToLong() },
            pace = saved.pace,
            table = saved.table,
        ).let { choose(it, it.mode) }

    /** Vrai si [mode] attend un nombre que ce lot n'a pas encore (CA-29.5). Un bac sans lot ne demande rien. */
    public fun lacksCount(mode: FeedingMode): Boolean =
        !mode.needsTimes && overview.current != null && overview.current.stock !is StockReading.Known

    /** Passe à [mode]. Les heures que l'éleveur n'a pas choisies suivent la méthode ; les siennes restent. */
    public fun choose(
        entry: FeedingEntry,
        mode: FeedingMode,
    ): FeedingEntry {
        val times = entry.meals.map { it.time }
        val chosen = entry.copy(mode = mode)
        return when {
            mode.needsTimes && times.isEmpty() -> withOwnTimes(chosen)
            !mode.needsTimes && untouched(entry) -> chosen.withTimes(emptyList())
            else -> chosen
        }
    }

    /**
     * Les repas qu'il vient de laisser ; sinon les heures de ses quantités déjà enregistrées, chacune avec la sienne ; sinon les
     * heures que l'app propose.
     */
    public fun withOwnTimes(entry: FeedingEntry): FeedingEntry {
        val hours = saved.ownQuantities.keys.sorted()
        return when {
            entry.aside.isNotEmpty() -> entry.copy(meals = entry.aside, aside = emptyList())
            hours.isEmpty() -> entry.withTimes(usualTimes)
            entry.unitId == savedUnit -> entry.copy(meals = hours.map { MealEntry(it, savedAmount(it)) })
            else -> entry.withTimes(hours)
        }
    }

    /** Vrai si les heures montrées sont encore celles de l'app, sans rien de l'éleveur. */
    private fun untouched(entry: FeedingEntry): Boolean =
        saved.times.isEmpty() && entry.meals.all { it.amount == null } && entry.meals.map { it.time } == usualTimes

    /** « Je ne sais pas » (CA-29.4) : la question suivante, ou la méthode proposée. */
    public fun advise(answers: List<Boolean>): AdviceStep = MethodAdvisor(meals).next(answers)

    /** Toutes les [interval], de [first] à [last] (CA-29.2). */
    public fun filled(
        first: LocalTime,
        interval: Duration,
        last: LocalTime,
    ): List<LocalTime> = MealTimes(meals).every(first, interval, last)

    public fun problems(entry: FeedingEntry): Set<FeedingProblem> =
        buildSet {
            if (entry.mode.needsTimes && entry.meals.isEmpty()) add(FeedingProblem.NoMeal)
            if (entry.mode == FeedingMode.OwnQuantities && entry.meals.any { !it.isSaid }) add(FeedingProblem.QuantityMissing)
            if (entry.mode == FeedingMode.OwnPercent) {
                if (entry.percentHundredths == null) {
                    add(FeedingProblem.PercentMissing)
                } else if (entry.percent == null) {
                    add(FeedingProblem.PercentOutOfRange)
                }
            }
        }

    /**
     * Ce qui s'enregistre. Des quantités incomplètes dans une autre unité ne remplacent pas celles déjà enregistrées ; sans rien
     * d'enregistré, elles se gardent. L'alerte de dépassement reste telle qu'elle était.
     */
    public fun choices(entry: FeedingEntry): FeedingChoices =
        saved.copy(
            times = entry.meals.map { it.time },
            pace = entry.pace,
            table = entry.table,
            ownPct = entry.percent ?: saved.ownPct,
            ownQuantities = quantities(entry),
        )

    private fun quantities(entry: FeedingEntry): Map<LocalTime, FeedQuantity> {
        val meals = entry.meals.ifEmpty { entry.aside }
        val said = meals.filter { it.isSaid }
        val partial = said.size < meals.size
        val replaces = saved.ownQuantities.isNotEmpty() && entry.unitId != savedUnit
        return if (said.isEmpty() || (partial && replaces)) {
            saved.ownQuantities
        } else {
            said.mapNotNull { meal -> meal.quantity(entry.unitId)?.let { meal.time to it } }.toMap()
        }
    }

    private fun savedAmount(time: LocalTime): Long? =
        when (val quantity = saved.ownQuantities[time]) {
            is FeedQuantity.Units -> quantity.halfUnits.takeIf { quantity.unitId == savedUnit }
            is FeedQuantity.Grams -> quantity.grams.takeIf { savedUnit == null }
            null -> null
        }

    private fun MealEntry.quantity(unitId: String?): FeedQuantity? =
        amount?.let { if (unitId == null) FeedQuantity.Grams(it) else FeedQuantity.Units(it, unitId) }

    private val MealEntry.isSaid: Boolean get() = amount != null && amount > 0

    /** Le pourcentage de l'éleveur s'il est entre 0, exclu, et 100. */
    private val FeedingEntry.percent: Double?
        get() = percentHundredths?.let { it / HUNDREDTHS }?.takeIf { it > 0 && it <= HUNDREDTHS }

    /** « À satiété » et « Mes quantités » ont des heures ; les autres méthodes peuvent les laisser suivre le poids. */
    private val FeedingMode.needsTimes: Boolean get() = this == FeedingMode.Satiety || this == FeedingMode.OwnQuantities

    private companion object {
        /** Des centièmes dans une unité, et le plus grand pourcentage. */
        const val HUNDREDTHS = 100.0
    }
}
