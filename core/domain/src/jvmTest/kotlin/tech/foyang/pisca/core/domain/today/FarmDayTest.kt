package tech.foyang.pisca.core.domain.today

import kotlinx.datetime.LocalDateTime
import tech.foyang.pisca.core.domain.engine.meal.UnitWeights
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.PiscaId
import kotlin.test.Test
import kotlin.test.assertEquals

class FarmDayTest {
    private val bowl = FeedingUnit(PiscaId.new(), "bol")
    private val box = FeedingUnit(PiscaId.new(), name = null, measuringBox = true)

    private fun measure(vararg units: FeedingUnit) =
        FarmDay(
            Farm(FarmId.new(), null, "CM", "Africa/Douala"),
            LocalDateTime(2027, 1, 11, 7, 0),
            tanks = emptyList(),
            units = units.toList(),
            weights = UnitWeights(emptyList()),
        ).measure

    @Test
    fun `le bouton mesure avec la boîte de l'accueil, sinon la première unité, jamais une unité retirée`() {
        assertEquals(box, measure(bowl, box))
        assertEquals(bowl, measure(bowl.copy(id = PiscaId.new(), inUse = false), bowl))
        assertEquals(bowl, measure(box.copy(inUse = false), bowl))
        assertEquals(null, measure(box.copy(inUse = false), bowl.copy(inUse = false)))
    }
}
