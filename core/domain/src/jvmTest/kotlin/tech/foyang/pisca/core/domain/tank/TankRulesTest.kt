package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.model.TankShape
import kotlin.test.Test
import kotlin.test.assertEquals

class TankRulesTest {
    @Test
    fun `volume d'un bac rectangulaire et d'un bac rond`() {
        assertEquals(4_000, TankRules.liters(TankShape.Rectangular(200, 200, 100)))
        // π × 1 m² × 1 m = 3,14159 m³, arrondi au litre.
        assertEquals(3_142, TankRules.liters(TankShape.Round(200, 100)))
        assertEquals(750, TankRules.liters(TankShape.Known(750)))
    }

    @Test
    fun `une dimension nulle ou negative dit quel champ corriger`() {
        assertEquals(
            listOf(TankProblem.LengthNotPositive, TankProblem.WaterDepthNotPositive),
            TankRules.problems("Bac", TankShape.Rectangular(0, 200, -5)),
        )
        assertEquals(listOf(TankProblem.DiameterNotPositive), TankRules.problems("Bac", TankShape.Round(0, 100)))
        assertEquals(listOf(TankProblem.VolumeNotPositive), TankRules.problems("Bac", TankShape.Known(0)))
        assertEquals(listOf(TankProblem.NameBlank), TankRules.problems(" ", TankShape.Known(10)))
    }

    @Test
    fun `au-dela de 1 000 m3 le bac est refuse, 1 000 m3 juste passe`() {
        assertEquals(emptyList(), TankRules.problems("Étang", TankShape.Known(TankRules.MAX_VOLUME_LITERS)))
        assertEquals(listOf(TankProblem.VolumeTooLarge), TankRules.problems("Étang", TankShape.Known(TankRules.MAX_VOLUME_LITERS + 1)))
        assertEquals(listOf(TankProblem.VolumeTooLarge), TankRules.problems("Étang", TankShape.Rectangular(5_000, 5_000, 100)))
    }

    @Test
    fun `un volume qui s'arrondit a zero litre est refuse`() {
        assertEquals(listOf(TankProblem.VolumeNotPositive), TankRules.problems("Seau", TankShape.Rectangular(1, 1, 1)))
    }
}
