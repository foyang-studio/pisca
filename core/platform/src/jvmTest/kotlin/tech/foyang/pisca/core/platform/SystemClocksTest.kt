package tech.foyang.pisca.core.platform

import kotlin.test.Test
import kotlin.test.assertTrue

class SystemClocksTest {
    @Test
    fun `l'horloge du processus avance et part du lancement`() {
        val first = SystemClocks.processUptimeMillis()
        val second = SystemClocks.processUptimeMillis()
        assertTrue(first >= 0, "le processus est lancé avant sa première lecture")
        assertTrue(second >= first, "l'horloge du processus ne recule jamais")
    }
}
