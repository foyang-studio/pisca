package tech.foyang.pisca.core.domain.engine.feed

import kotlinx.datetime.LocalDate
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import tech.foyang.pisca.core.domain.engine.growth.GrowthModel
import tech.foyang.pisca.core.domain.engine.ration.RationEngine
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** A §0.6, méthode 1 (CA-61.1), et G6.1 : son premier calcul, la tolérance restant à fixer (golden-tests.md). */
class FeedPlannerTest {
    private val species = RealSpeciesPack.parameters
    private val planner = FeedPlanner(RationEngine(species.ration, species.packVersion), temperatureC = 28.0)
    private val curve = GrowthModel(species.growth.defaultCurve)
    private val stocked = LocalDate(2026, 6, 1)

    @Test
    fun `G6_1, premier calcul - 500 poissons depuis 6 g, courbe terrain, 24 semaines, survie 95 pour cent, 28 °C`() {
        val survival = 0.95
        val days = 168
        val plan = planner.plan(stocked, 0 until days, 500.0, 1 - survival.pow(1.0 / days), curve)
        val totalG = plan.sumOf { it.grams }
        // 825,8 kg, 50 % au-dessus des 551 kg d'Oladele : la tolérance de G6.1 reste à fixer (envoyé à la coordination).
        // Ce test fige le premier calcul, il ne valide pas G6.1.
        assertEquals(G6_1_FIRST_RUN_G, totalG)
        assertEquals(
            mapOf("2" to 10_669L, "3" to 19_327L, "4.5" to 64_104L, "6" to 731_653L),
            plan.groupBy { it.pelletMm }.mapValues { (_, v) ->
                v.sumOf { it.grams }
            },
        )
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
        assertFailsWith<IllegalStateException> { planner.plan(stocked, 200..201, 1.0, 0.0, curve) }
    }

    private companion object {
        const val G6_1_FIRST_RUN_G = 825_753L
    }
}
