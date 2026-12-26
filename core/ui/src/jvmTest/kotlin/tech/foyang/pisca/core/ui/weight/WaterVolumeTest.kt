package tech.foyang.pisca.core.ui.weight

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import tech.foyang.pisca.core.ui.format.waterVolume
import kotlin.test.Test
import kotlin.test.assertEquals

/** CA-02.1 : m³ et litres, et les litres seuls sous un dixième de m³ (« 0,0 m³ · 5 L » ne dit rien). */
@OptIn(ExperimentalTestApi::class)
class WaterVolumeTest {
    @Test
    fun `sous un dixième de m³, seuls les litres s'affichent`() =
        runComposeUiTest {
            val texts = mutableMapOf<Long, String>()
            setContent { listOf(5L, 99L, 100L, 503L, 12_000L).forEach { texts[it] = waterVolume(it) } }
            waitForIdle()
            val expected =
                mapOf(
                    5L to "5 L d’eau",
                    99L to "99 L d’eau",
                    100L to "0,1 m³ · 100 L d’eau",
                    503L to "0,5 m³ · 503 L d’eau",
                    12_000L to "12,0 m³ · 12\u202F000 L d’eau",
                )
            assertEquals(expected, texts.toMap())
        }
}
