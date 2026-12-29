package tech.foyang.pisca.core.ui.tank

import tech.foyang.pisca.core.designsystem.water.TankOutline
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import kotlin.test.Test
import kotlin.test.assertEquals

class TankPictureTest {
    @Test
    fun `les dimensions saisies arrivent au dessin, un volume seul reste sans forme`() {
        assertEquals(TankOutline.Rectangular(150, 70, 100), TankShape.Rectangular(150, 70, 100).outline())
        assertEquals(TankOutline.Round(80, 95), TankShape.Round(80, 95).outline())
        assertEquals(TankOutline.Unknown, TankShape.Known(1_000).outline())
    }

    @Test
    fun `chaque type de bac a sa matière`() {
        assertEquals(TankType.entries.map { it.name }, TankType.entries.map { it.material().name })
    }
}
