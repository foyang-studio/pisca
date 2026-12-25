package tech.foyang.pisca.core.domain.engine.density

import tech.foyang.pisca.core.domain.engine.RealSpeciesPack
import kotlin.test.Test
import kotlin.test.assertEquals

/** G5 de `golden-tests.md`, repris tel quel, sur le SpeciesPack réel. */
class DensityGoldenTest {
    private val density = DensityCalculator(RealSpeciesPack.parameters.density)

    @Test
    fun `G5_1 - 300 poissons, survie 0,9, 500 g visés, 40 kg par m³, 135 kg et 3,375 m³`() {
        assertEquals(40.0, density.maxKgPerM3(WaterRenewal.Static))
        assertEquals(135.0, density.finalBiomassKg(300, 500.0), 1e-9)
        val volume = density.recommendedVolumeM3(300, 500.0, WaterRenewal.Static)
        assertEquals(3.375, volume, 1e-9)
        assertEquals(3.4, Math.round(volume * 10) / 10.0)
    }

    @Test
    fun `G5_2 - bac de 4 m³ portant 142,8 kg, 35,7 kg par m³`() = assertEquals(35.7, density.densityKgPerM3(142.8, 4.0), 1e-9)
}
