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
import kotlin.test.assertTrue

/**
 * CA-10.2 en golden complet (05 §8) : bac de 4 m³, 300 alevins le 20 juillet, 22 morts et 40 vendus connus,
 * 600 g estimés aujourd'hui, 9 sacs à 19 500 F. Date du jour injectée : 2026-12-09, celle de G6.2.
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
    fun `CA-10_2 - coût engagé, l'aliment seul étant donné - 9 sacs à 19 500 F`() {
        // Le prix d'un alevin et les autres dépenses manquent à 05 §8 : le cas ne donne que l'aliment.
        val xaf = { minor: Long -> Money(minor, CurrencyCode.XAF) }
        assertEquals(xaf(175_500), EngagedCost.of(300, xaf(0), 9, xaf(19_500), xaf(0)))
    }

    @Test
    fun `CA-10_2 - jour du cycle et date prévue au poids de vente visé`() {
        val model = GrowthModel(species.growth.defaultCurve).recalibrate(day.toDouble(), 600.0)!!
        // 600 g au jour 142 : 16,7 jours de retard sur la courbe terrain ; 800 g au jour 176,2 → 12 janvier 2027.
        assertEquals(LocalDate(2027, 1, 12), CycleCalendar.dateAtWeight(stockedOn, model, species.twin.targetWeightG.value))
        assertTrue(model.shiftDays < 0)
    }
}
