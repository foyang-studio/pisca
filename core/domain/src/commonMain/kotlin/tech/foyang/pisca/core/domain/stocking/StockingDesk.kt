package tech.foyang.pisca.core.domain.stocking

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import tech.foyang.pisca.core.domain.engine.density.DensityCalculator
import tech.foyang.pisca.core.domain.engine.density.WaterRenewal
import tech.foyang.pisca.core.domain.engine.stock.StockEstimator
import tech.foyang.pisca.core.domain.engine.stock.StockEvent
import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.engine.stock.TakeoverRefusal
import tech.foyang.pisca.core.domain.engine.twin.EngagedCost
import tech.foyang.pisca.core.domain.engine.twin.StandingStock
import tech.foyang.pisca.core.domain.engine.twin.Weighing
import tech.foyang.pisca.core.domain.engine.twin.WeightEstimate
import tech.foyang.pisca.core.domain.engine.twin.WeightEstimator
import tech.foyang.pisca.core.domain.engine.valueOrNull
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.Tank

/**
 * Le bac où mettre un lot, et ce qu'il faut savoir pour le faire : [today] à l'heure de la ferme, sa devise, le modèle de
 * son espèce. Il juge une saisie et dit ce qu'elle donne ; il n'écrit rien.
 *
 * @property species `null` si aucun pack ne connaît l'espèce de la ferme : le lot s'enregistre, sans estimation.
 * @property underWay ce que l'accueil a répondu : un cycle était-il déjà en cours ? C'est la réponse proposée.
 * @property occupied le bac a déjà un lot en cours ; il n'en reçoit pas un second (CA-11.2).
 */
public data class StockingDesk(
    val tank: Tank,
    val today: LocalDate,
    val currency: CurrencyCode,
    val species: SpeciesModel?,
    val underWay: Boolean,
    val occupied: Boolean,
) {
    /** La saisie de départ : un lot qui commence est daté d'aujourd'hui, un lot en cours attend sa date. */
    public fun blank(): StockingEntry = StockingEntry(underWay, stockedOn = today.takeUnless { underWay })

    /** Ce qu'il faut corriger ; vide si la saisie peut s'enregistrer. */
    public fun problems(entry: StockingEntry): List<StockingProblem> =
        buildList {
            when {
                entry.stockedOn == null -> add(StockingProblem.DateMissing)
                entry.stockedOn > today -> add(StockingProblem.DateInFuture)
            }
            if (entry.stockedCount == 0L) add(StockingProblem.StartCountZero)
            if (entry.stockedWeightG == 0L) add(StockingProblem.StockedWeightZero)
            if (entry.targetWeightG == 0L) add(StockingProblem.TargetWeightZero)
            if (entry.underWay) addAll(takeoverProblems(entry))
        }

    private fun takeoverProblems(entry: StockingEntry): List<StockingProblem> =
        buildList {
            if (entry.headcount == Headcount.Approximate) addAll(rangeProblems(entry))
            if (entry.headcount == Headcount.FromStart && entry.stockedCount == null) add(StockingProblem.StartCountMissing)
            if (entry.meanWeightG == 0L) add(StockingProblem.MeanWeightZero)
            if (entry.soldTotal.isGiven() && !entry.soldCount.isGiven() && !entry.soldWeightG.isGiven()) {
                add(StockingProblem.SaleWithoutQuantity)
            }
            val bagsWithoutPrice = entry.feedBags.isGiven() && entry.bagPrice == null
            val priceWithoutBags = entry.bagPrice.isGiven() && entry.feedBags == null
            if (bagsWithoutPrice || priceWithoutBags) add(StockingProblem.BagsIncomplete)
            if (entry.impossible() != null) add(StockingProblem.MoreGoneThanStocked)
        }

    private fun rangeProblems(entry: StockingEntry): List<StockingProblem> =
        when {
            entry.low == null || entry.high == null -> listOf(StockingProblem.RangeIncomplete)
            entry.low > entry.high -> listOf(StockingProblem.RangeReversed)
            else -> emptyList()
        }

    /** Ce que la saisie donne, à chaque lettre tapée : le même calcul que l'app refera depuis le journal. */
    public fun preview(entry: StockingEntry): StockingPreview {
        val day = entry.stockedOn?.takeIf { it <= today }?.daysUntil(today)
        val impossible = entry.impossible()
        val stock = if (day == null || impossible != null) null else stock(entry, entry.stockedOn)
        val weight = if (day == null || !entry.underWay) null else weight(entry, day)
        val fish = stock?.fish?.valueOrNull
        return StockingPreview(
            day = day,
            stock = stock,
            weight = weight,
            biomassG = if (fish == null || weight == null) null else StandingStock.biomassG(fish, weight),
            spent = spent(entry),
            load = if (entry.underWay) null else load(entry),
            impossible = impossible,
        )
    }

    private fun stock(
        entry: StockingEntry,
        stockedOn: LocalDate,
    ): StockReading? {
        val estimator = species?.parameters?.let { StockEstimator(it.mortality) }
        val events = if (entry.underWay) entry.stockEvents(today) else emptyList()
        return events?.let { estimator?.read(stockedOn, entry.stockedCount.given(), it, today) }
    }

    private fun weight(
        entry: StockingEntry,
        day: Int,
    ): WeightEstimate? =
        species?.parameters?.let { parameters ->
            val weighing = entry.meanWeightG.given()?.let { Weighing(day, it.toDouble()) }
            val told = entry.stockedWeightG.given()?.toDouble()
            WeightEstimator(parameters.growth.defaultCurve, parameters.twin).estimate(day, weighing, told)
        }

    private fun load(entry: StockingEntry): HarvestLoad? {
        val parameters = species?.parameters
        val count = entry.stockedCount.given()
        if (parameters == null || count == null) return null
        val target = entry.targetWeightG.given()?.toDouble() ?: parameters.twin.targetWeightG.value
        val density = DensityCalculator(parameters.density)
        val volumeM3 = tank.volumeLiters / LITERS_PER_M3
        return HarvestLoad(
            kgPerM3 = density.densityKgPerM3(density.finalBiomassKg(count, target), volumeM3),
            maxKgPerM3 = density.maxKgPerM3(WaterRenewal.Static),
            recommendedM3 = density.recommendedVolumeM3(count, target, WaterRenewal.Static),
        )
    }

    /** Seulement ce qui est écrit : un achat dont il manque le nombre ou le prix n'est pas compté. */
    private fun spent(entry: StockingEntry): Money? {
        val bought = entry.stockedCount != null && entry.unitPrice != null
        val fed = entry.underWay && entry.feedBags != null && entry.bagPrice != null
        val other = entry.otherSpending?.takeIf { entry.underWay }
        if (!bought && !fed && other == null) return null
        return EngagedCost.of(
            fingerlings = entry.stockedCount?.takeIf { bought } ?: 0,
            fingerlingPrice = money(entry.unitPrice?.takeIf { bought }),
            feedBags = entry.feedBags?.takeIf { fed } ?: 0,
            bagPrice = money(entry.bagPrice?.takeIf { fed }),
            otherSpending = money(other),
        )
    }

    internal fun money(minor: Long?): Money = Money(minor ?: 0, currency)

    private companion object {
        /** Conversion d'unité, pas une valeur zootechnique (liste blanche de R10). */
        const val LITERS_PER_M3 = 1_000.0
    }
}

/** Écrit et utile : zéro mort ou zéro vendu ne dit rien de plus que rien. */
internal fun Long?.given(): Long? = takeIf { it != null && it > 0 }

private fun Long?.isGiven(): Boolean = given() != null

/** Le refus de CA-10.1 : seulement quand l'effectif d'aujourd'hui se déduit du départ (CA-10.6). */
private fun StockingEntry.impossible(): TakeoverRefusal? =
    stockedCount
        ?.takeIf { underWay && headcount == Headcount.FromStart }
        ?.let { TakeoverRefusal(it, deaths ?: 0, soldCount ?: 0) }
        ?.takeIf { it.excess > 0 }

/** Les deux bornes écrites, dans l'ordre ; `null` sinon. */
private fun StockingEntry.range(): LongRange? = if (low == null || high == null || low > high) null else low..high

/** Ce que l'effectif lira du journal une fois le lot repris ; `null` tant que la fourchette n'est pas lisible. */
private fun StockingEntry.stockEvents(today: LocalDate): List<StockEvent>? {
    val declared =
        when (headcount) {
            Headcount.Approximate -> range()?.let { StockEvent.Declared(today, it.first, it.last) } ?: return null
            Headcount.FromStart -> null
            Headcount.Unknown -> StockEvent.DeclaredUnknown(today)
        }
    val sale =
        when {
            soldCount.given() != null -> StockEvent.Sale(today, checkNotNull(soldCount))
            soldWeightG.given() != null -> StockEvent.DeclaredUnknown(today)
            else -> null
        }
    return listOfNotNull(deaths.given()?.let { StockEvent.Deaths(today, it) }, sale, declared)
}
