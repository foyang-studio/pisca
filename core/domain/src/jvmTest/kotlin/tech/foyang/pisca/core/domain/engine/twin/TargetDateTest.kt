package tech.foyang.pisca.core.domain.engine.twin

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Le poids visé vu d'aujourd'hui : jamais une date passée (remarque de revue sur la #29). */
class TargetDateTest {
    private val curve = RealSpeciesPack.parameters.growth.defaultCurve
    private val stockedOn = LocalDate(2026, 7, 20)

    private fun onDay(day: Int) = stockedOn.plus(day, DateTimeUnit.DAY)

    @Test
    fun `alevins de 4 g, poids visé 3 g - déjà atteint, pas le 17 juillet`() {
        val fry = HeldCurve(curve, Weighing(0, 4.0))
        // La courbe seule remonte avant la mise en charge : ln(3 / 4) / 0,092806 = −3,1 jours.
        assertEquals(LocalDate(2026, 7, 17), CycleCalendar.dateAtWeight(stockedOn, fry, 3.0))
        assertEquals(TargetDate.AlreadyReached, CycleCalendar.targetDate(stockedOn, stockedOn, fry, 3.0))
        assertEquals(TargetDate.AlreadyReached, CycleCalendar.targetDate(stockedOn, stockedOn, fry, 4.0))
        assertEquals(TargetDate.Expected(LocalDate(2026, 12, 31)), CycleCalendar.targetDate(stockedOn, stockedOn, fry, 800.0))
    }

    @Test
    fun `lot pesé au-dessus de sa cible - déjà atteint le jour de la pesée et après`() {
        val heavy = HeldCurve(curve, Weighing(150, 900.0))
        assertEquals(TargetDate.AlreadyReached, CycleCalendar.targetDate(stockedOn, onDay(150), heavy, 800.0))
        assertEquals(TargetDate.AlreadyReached, CycleCalendar.targetDate(stockedOn, onDay(170), heavy, 800.0))
        assertEquals(TargetDate.BeyondCurve, CycleCalendar.targetDate(stockedOn, onDay(150), heavy, 950.0))
    }

    @Test
    fun `lot qui passe la cible après sa pesée - la date tombe aujourd'hui, puis déjà atteint`() {
        // G4bis : 600 g au jour 142, 800 g au jour 176,2 → 12 janvier 2027.
        val held = HeldCurve(curve, Weighing(142, 600.0))
        assertEquals(TargetDate.Expected(LocalDate(2027, 1, 12)), CycleCalendar.targetDate(stockedOn, onDay(142), held, 800.0))
        assertEquals(TargetDate.Expected(LocalDate(2027, 1, 12)), CycleCalendar.targetDate(stockedOn, onDay(176), held, 800.0))
        assertEquals(TargetDate.AlreadyReached, CycleCalendar.targetDate(stockedOn, onDay(177), held, 800.0))
    }

    @Test
    fun `au-delà de la courbe, et aujourd'hui avant la mise en charge`() {
        val packCurve = HeldCurve(curve)
        assertEquals(TargetDate.BeyondCurve, CycleCalendar.targetDate(stockedOn, onDay(30), packCurve, 1_000.0))
        assertFailsWith<IllegalArgumentException> {
            CycleCalendar.targetDate(stockedOn, LocalDate(2026, 7, 19), packCurve, 800.0)
        }
    }
}
