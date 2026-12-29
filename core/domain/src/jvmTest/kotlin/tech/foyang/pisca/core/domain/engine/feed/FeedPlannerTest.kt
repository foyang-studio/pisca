package tech.foyang.pisca.core.domain.engine.feed

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.domain.engine.ration.RationEngine
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.domain.engine.twin.HeldCurve
import tech.foyang.pisca.core.domain.engine.twin.Weighing
import tech.foyang.pisca.core.domain.engine.twin.WeightSignal
import tech.foyang.pisca.core.model.feed.OrderTiming
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A §0.6, méthodes 1 et 2 (CA-61.1), et G6.1. G6.1 est un écart ouvert (golden-tests.md) : 611,7 kg par la table de
 * terrain, proposée, et 825,8 kg par la table mélangée, contre 551 kg chez Oladele. Ces tests ne valident pas G6.1, ils
 * figent le calcul contre les régressions.
 */
class FeedPlannerTest {
    private val species = RealSpeciesPack.parameters
    private val engine = RationEngine(species.ration, species.packVersion)
    private val planner = FeedPlanner(engine, temperatureC = 28.0, table = RationTable.Blended)
    private val curve = HeldCurve(species.growth.defaultCurve)
    private val stocked = LocalDate(2026, 6, 1)

    @Test
    fun `non-régression de G6_1, méthode 1 - 500 poissons depuis 6 g, courbe terrain, 24 semaines, survie 95 pour cent, 28 °C`() {
        val survival = 0.95
        val days = 168
        val plan = planner.plan(stocked, 0 until days, 500.0, 1 - survival.pow(1.0 / days), curve)
        val totalG = plan.sumOf { it.grams }
        // 825,8 kg, 50 % au-dessus des 551 kg d'Oladele : écart ouvert, tranché à la porte de M2 (jalons.md).
        assertEquals(G6_1_BY_RATION_G, totalG)
        assertEquals(
            mapOf("2" to 10_669L, "3" to 19_327L, "4.5" to 64_104L, "6" to 731_653L),
            plan.groupBy { it.pelletMm }.mapValues { (_, v) ->
                v.sumOf { it.grams }
            },
        )
    }

    @Test
    fun `non-régression de G6_1, méthode 2 - la production fois l'indice cible, et l'indice implicite au-dessus de fcr_bad`() {
        val need = needs.need(stocked, 0 until G6_1_DAYS, 500.0, g61Mortality, curve)
        assertEquals(G6_1_BY_RATION_G, need.byRationG)
        // Production 425 430 g (3 kg au départ, 475 poissons de 883 g au jour 167, morts compris) × 1,2 = 510 516 g.
        assertEquals(425_430, need.productionG)
        assertEquals(510_516, need.byTargetFcrG)
        assertEquals(510_516, need.lowG)
        assertEquals(G6_1_BY_RATION_G, need.highG)
        assertEquals(1.941, need.impliedFcr!!, 0.001)
        assertEquals(setOf(FeedNeedSignal.ImpliedFcrAboveBad), need.signals)
    }

    @Test
    fun `non-régression de G6_1, table de terrain proposée - 611,7 kg, encore 11 pour cent au-dessus d'Oladele, sans signal`() {
        val proposed = FeedPlanner(engine, temperatureC = 28.0)
        val plan = proposed.plan(stocked, 0 until G6_1_DAYS, 500.0, g61Mortality, curve)
        assertEquals(
            mapOf("2" to 10_061L, "3" to 18_054L, "4.5" to 57_769L, "6" to 525_830L),
            plan.groupBy { it.pelletMm }.mapValues { (_, days) -> days.sumOf { it.grams } },
        )
        val need = FeedNeedEstimator(proposed, species.fcr).need(stocked, 0 until G6_1_DAYS, 500.0, g61Mortality, curve)
        assertEquals(611_714L, need.byRationG)
        assertEquals(510_516, need.lowG)
        assertEquals(need.byRationG, need.highG)
        assertEquals(1.438, need.impliedFcr!!, 0.001)
        assertEquals(emptySet(), need.signals)
    }

    @Test
    fun `sous 70 g, la ration du pack reste sous fcr_bad - aucun signal, et la méthode 2 peut être la plus haute`() {
        val need = needs.need(stocked, 0..34, 500.0, 0.0, curve)
        assertTrue(need.impliedFcr!! < 1.6)
        assertEquals(emptySet(), need.signals)
        assertEquals(need.byRationG, need.lowG)
        assertEquals(need.byTargetFcrG, need.highG)
    }

    @Test
    fun `sans production, ni indice implicite, ni méthode 2, ni signal`() {
        val oneDay = needs.need(stocked, 50..50, 10.0, 0.0, curve)
        assertEquals(0, oneDay.productionG)
        assertNull(oneDay.impliedFcr)
        assertEquals(0, oneDay.byTargetFcrG)
        assertEquals(emptySet(), oneDay.signals)
        val noFish = needs.need(stocked, 0..10, 0.0, 0.0, curve)
        assertEquals(0, noFish.byRationG)
        assertNull(noFish.impliedFcr)
    }

    @Test
    fun `les morts comptent dans la production - au poids du jour où ils sortent`() {
        val alive = needs.need(stocked, 0..56, 100.0, 0.0, curve).productionG
        val dying = needs.need(stocked, 0..56, 100.0, 0.01, curve).productionG
        val noDeadCounted = (100.0 * 0.99.pow(56) * 184 - 600).toLong()
        assertEquals(100 * 184 - 600L, alive)
        assertTrue(dying in (noDeadCounted + 1) until alive, "production $dying")
    }

    @Test
    fun `au-delà de la courbe, le poids est tenu et la production n'augmente plus`() {
        val toEnd = needs.need(stocked, 0..168, 100.0, 0.0, curve).productionG
        assertEquals(toEnd, needs.need(stocked, 0..180, 100.0, 0.0, curve).productionG)
    }

    @Test
    fun `lot en retard - 600 g au jour 142, pas vendu au jour 190 - le plan tient 895 g, signalé, et garde sa date de commande`() {
        val late = HeldCurve(species.growth.defaultCurve, Weighing(142, 600.0))
        val plan = planner.plan(stocked, 190..192, 238.0, 0.0, late)
        assertEquals(3, plan.size)
        assertTrue(plan.all { it.signals == setOf(WeightSignal.BeyondCurve) && it.pelletMm == "6" })
        assertEquals(1, plan.map { it.grams }.distinct().size)
        assertEquals(planner.plan(stocked, 168..168, 238.0, 0.0, curve).single().grams, plan.first().grams)
        val today = plan.first().date
        val forecast =
            FeedForecaster(OrderTiming(2, 1)).forecast(
                today,
                plan,
                mapOf("6" to 0L),
                mapOf("6" to plan[1].grams),
                mapOf("6" to 15_000L),
            )
        assertEquals(plan[2].date, forecast.single().ruptureOn)
        assertEquals(plan[2].date.minus(3, DateTimeUnit.DAY), forecast.single().orderBy)
        assertTrue(needs.need(stocked, 190..192, 238.0, 0.0, late).byRationG > 0)
    }

    @Test
    fun `lot en avance - 800 g au jour 100 - au jour 150 le plan tient le dernier poids de la courbe, signalé`() {
        val early = HeldCurve(species.growth.defaultCurve, Weighing(100, 800.0))
        val plan = planner.plan(stocked, 150..152, 100.0, 0.0, early)
        assertTrue(plan.all { it.signals == setOf(WeightSignal.BeyondCurve) })
        assertEquals(planner.plan(stocked, 168..168, 100.0, 0.0, curve).single().grams, plan.first().grams)
    }

    @Test
    fun `un plan qui traverse la fin de la courbe - sans signal jusqu'au jour 168, tenu et signalé après`() {
        val plan = planner.plan(stocked, 160..175, 100.0, 0.0, curve)
        assertEquals(16, plan.size)
        assertTrue(plan.take(9).all { it.signals.isEmpty() })
        assertTrue(plan.drop(9).all { it.signals == setOf(WeightSignal.BeyondCurve) })
        assertEquals(
            1,
            plan
                .drop(8)
                .map { it.grams }
                .distinct()
                .size,
        )
        assertTrue(
            plan
                .take(9)
                .map { it.grams }
                .distinct()
                .size > 1,
        )
    }

    @Test
    fun `un plan qui commence avant la dernière pesée est refusé`() {
        val anchored = HeldCurve(species.growth.defaultCurve, Weighing(142, 600.0))
        assertFailsWith<IllegalArgumentException> { planner.plan(stocked, 100..101, 1.0, 0.0, anchored) }
    }

    @Test
    fun `chaque jour son granulé, sa date, ses grammes, et au-delà de la courbe, le dernier poids`() {
        val plan = planner.plan(stocked, 166..170, 100.0, 0.0, curve)
        assertEquals(5, plan.size)
        assertEquals(LocalDate(2026, 11, 14), plan.first().date)
        assertEquals(plan[2].grams, plan[4].grams)
        assertTrue(plan.all { it.grams > 0 })
    }

    @Test
    fun `sans poisson, aucun aliment, et une période ou un départ hors de la courbe sont refusés`() {
        assertTrue(planner.plan(stocked, 0..3, 0.0, 0.0, curve).all { it.grams == 0L })
        assertFailsWith<IllegalArgumentException> { planner.plan(stocked, 5..4, 1.0, 0.0, curve) }
        assertFailsWith<IllegalArgumentException> { planner.plan(stocked, -1..4, 1.0, 0.0, curve) }
        assertFailsWith<IllegalArgumentException> { planner.plan(stocked, 0..4, -1.0, 0.0, curve) }
        assertFailsWith<IllegalArgumentException> { planner.plan(stocked, 0..4, 1.0, 1.5, curve) }
        assertFailsWith<IllegalArgumentException> { planner.plan(stocked, 0..4, 1.0, -0.1, curve) }
    }

    private val needs = FeedNeedEstimator(planner, species.fcr)
    private val g61Mortality = 1 - 0.95.pow(1.0 / G6_1_DAYS)

    private companion object {
        const val G6_1_DAYS = 168
        const val G6_1_BY_RATION_G = 825_753L
    }
}
