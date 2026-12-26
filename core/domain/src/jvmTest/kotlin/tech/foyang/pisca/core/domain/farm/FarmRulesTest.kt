package tech.foyang.pisca.core.domain.farm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FarmRulesTest {
    @Test
    fun `un nom vide ou absent devient null`() {
        assertNull(FarmRules.name(null))
        assertNull(FarmRules.name("   "))
        assertEquals("Audrey Aqua Fish", FarmRules.name("  Audrey Aqua Fish "))
    }

    @Test
    fun `la longueur se compte sur le nom nettoye`() {
        assertTrue(FarmRules.nameFits(null))
        assertTrue(FarmRules.nameFits(" " + "a".repeat(FarmRules.MAX_NAME_LENGTH) + " "))
        assertFalse(FarmRules.nameFits("a".repeat(FarmRules.MAX_NAME_LENGTH + 1)))
    }
}
