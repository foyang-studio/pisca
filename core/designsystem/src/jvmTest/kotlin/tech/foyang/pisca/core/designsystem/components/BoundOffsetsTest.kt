package tech.foyang.pisca.core.designsystem.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Les bornes d'une fourchette se lisent sous la bande, sans se toucher ni sortir du cadre. */
class BoundOffsetsTest {
    private fun offsets(
        start: Float,
        end: Float,
        low: Int = 40,
        high: Int = 40,
    ) = boundOffsets(WIDTH, start..end, low, high, GAP)

    @Test
    fun `une bande large porte chaque borne centrée sous son bord`() {
        assertEquals(30 to 230, offsets(50f, 250f))
    }

    @Test
    fun `une bande étroite écarte ses bornes également, sans chevauchement`() {
        // Centrées, elles commenceraient à 125 et 135 : 38 à gagner, 19 de chaque côté.
        assertEquals(106 to 154, offsets(145f, 155f))
    }

    @Test
    fun `une bande collée à un bout garde ses bornes dans le cadre`() {
        assertEquals(0 to 180, offsets(0f, 200f))
        assertEquals(80 to 260, offsets(100f, 300f))
        assertEquals(0 to 48, offsets(0f, 5f))
        assertEquals(212 to 260, offsets(295f, 300f))
    }

    @Test
    fun `quelles que soient la bande et la taille du texte, les bornes restent dans le cadre et séparées`() {
        for (low in 1..(WIDTH - GAP) / 2 step 7) {
            for (high in 1..(WIDTH - GAP) / 2 step 5) {
                for (start in 0..WIDTH step 20) {
                    for (end in start..WIDTH step 20) {
                        val (lowX, highX) = offsets(start.toFloat(), end.toFloat(), low, high)
                        assertTrue(lowX >= 0 && highX + high <= WIDTH && lowX + low + GAP <= highX, "$low $high $start $end")
                    }
                }
            }
        }
    }

    private companion object {
        const val WIDTH = 300
        const val GAP = 8
    }
}
