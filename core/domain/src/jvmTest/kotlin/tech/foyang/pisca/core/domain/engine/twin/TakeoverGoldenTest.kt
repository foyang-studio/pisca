package tech.foyang.pisca.core.domain.engine.twin

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.domain.engine.growth.GrowthModel
import tech.foyang.pisca.core.domain.engine.stock.StockEstimator
import tech.foyang.pisca.core.domain.engine.stock.StockEvent
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * CA-10.2 en golden complet (05 §8) : bac de 4 m³, 300 alevins le 20 juillet, 22 morts et 40 vendus connus,
 * 600 g estimés aujourd'hui. Date du jour injectée : 2026-12-09, celle de G6.2. Le coût engagé reste hors du golden :
 * 05 §8 donne 63 500 F sans leur ventilation, et le prix d'un alevin manque (décision de la coordination).
 */
class TakeoverGoldenTest {
    private val species = RealSpeciesPack.parameters
    private val stockedOn = LocalDate(2026, 7, 20)
    private val today = LocalDate(2026, 12, 9)
    private val day = CycleCalendar.cycleDay(stockedOn, today)

    private val fish =
        StockEstimator(species.mortality)
            .estimate(stockedOn, 300, listOf(StockEvent.Deaths(today, 22), StockEvent.Sale(today, 40)), today)
            .fish
    private val weight = WeightEstimator(species.growth.defaultCurve, species.twin).estimate(day, Weighing(day, 600.0))
    private val biomass = StandingStock.biomassG(fish, weight)

    @Test
    fun `CA-10_2 - 238 poissons, environ 143 kg, et leurs fourchettes`() {
        assertEquals(142, day)
        // 142 jours sans comptage : ⌈238 × 0,0005 × 142⌉ = ⌈16,898⌉ = 17 morts non vues au plus.
        assertEquals(Estimate(238, 221, 238), fish)
        assertEquals(Estimate(600, 540, 660), weight.grams)
        // 142,8 kg ; bornes par produit des bornes : 221 × 540 g et 238 × 660 g.
        assertEquals(Estimate(142_800, 119_340, 157_080), biomass)
    }

    @Test
    fun `CA-10_2 - valeur sur pied au prix habituel de 2 300 F le kilo, un seul arrondi`() {
        val value = StandingStock.value(biomass, Money(2_300, CurrencyCode.XAF))
        assertEquals(Estimate(328_440, 274_482, 361_284), value.minor)
        assertEquals(Money(328_440, CurrencyCode.XAF), value.central)
        assertEquals(Money(274_482, CurrencyCode.XAF), value.low)
        assertEquals(Money(361_284, CurrencyCode.XAF), value.high)
    }

    @Test
    fun `CA-10_2 - jour du cycle et date prévue au poids de vente visé`() {
        val model = GrowthModel(species.growth.defaultCurve).recalibrate(day.toDouble(), 600.0)!!
        // 600 g au jour 142 : 16,7 jours de retard sur la courbe terrain ; 800 g au jour 176,2 → 12 janvier 2027.
        val held = HeldCurve(species.growth.defaultCurve, Weighing(day, 600.0))
        assertEquals(LocalDate(2027, 1, 12), CycleCalendar.dateAtWeight(stockedOn, held, species.twin.targetWeightG.value))
        assertTrue(model.shiftDays < 0)
    }

    @Test
    fun `golden - alevins de 4 g au jour 0, 800 g le 31 décembre 2026, par la même courbe que leur poids`() {
        // Calcul à la main : 6 g rejoints au jour 4,369 (ln(1,5) / 0,092806) ; 800 g au jour 159,498 de la courbe,
        // 154 + 14 × ln(800 / 744) / ln(895 / 744) ; jour du cycle 163,867 → 164 → 20 juillet + 164 = 31 décembre.
        val fry = HeldCurve(species.growth.defaultCurve, Weighing(0, 4.0))
        assertEquals(163.867, fry.dayFor(species.twin.targetWeightG.value)!!, 1e-3)
        assertEquals(LocalDate(2026, 12, 31), CycleCalendar.dateAtWeight(stockedOn, fry, species.twin.targetWeightG.value))
        // Sous 6 g, au taux du premier segment : 5 g au jour 2,404 → 22 juillet.
        assertEquals(LocalDate(2026, 7, 22), CycleCalendar.dateAtWeight(stockedOn, fry, 5.0))
        assertEquals(LocalDate(2026, 7, 20), CycleCalendar.dateAtWeight(stockedOn, fry, 4.0))
    }

    @Test
    fun `une pesée au-dessus de la courbe a atteint le poids visé le jour de la pesée, pas un poids plus haut`() {
        val heavy = HeldCurve(species.growth.defaultCurve, Weighing(150, 900.0))
        assertEquals(150.0, heavy.dayFor(800.0))
        assertEquals(null, heavy.dayFor(950.0))
        assertEquals(null, HeldCurve(species.growth.defaultCurve).dayFor(1_000.0))
        assertFailsWith<IllegalArgumentException> { heavy.dayFor(0.0) }
    }
}
