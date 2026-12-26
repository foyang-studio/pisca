package tech.foyang.pisca.core.domain.engine.density

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DensityCalculatorTest {
    private val density = DensityCalculator(RealSpeciesPack.parameters.density)

    @Test
    fun `avec renouvellement quotidien, 100 kg par m³`() {
        assertEquals(100.0, density.maxKgPerM3(WaterRenewal.Daily))
        assertEquals(1.35, density.recommendedVolumeM3(300, 500.0, WaterRenewal.Daily), 1e-9)
    }

    @Test
    fun `un bac vide ne demande aucun volume et ne porte aucune charge`() {
        assertEquals(0.0, density.recommendedVolumeM3(0, 500.0, WaterRenewal.Static))
        assertEquals(0.0, density.densityKgPerM3(0.0, 4.0))
    }

    @Test
    fun `volume nul, biomasse, effectif ou poids négatifs refusés`() {
        assertFailsWith<IllegalArgumentException> { density.densityKgPerM3(10.0, 0.0) }
        assertFailsWith<IllegalArgumentException> { density.densityKgPerM3(-1.0, 4.0) }
        assertFailsWith<IllegalArgumentException> { density.finalBiomassKg(-1, 500.0) }
        assertFailsWith<IllegalArgumentException> { density.finalBiomassKg(300, 0.0) }
    }
}
