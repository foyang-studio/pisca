package tech.foyang.pisca.core.domain.today

import tech.foyang.pisca.core.domain.husbandry.MarkFed
import tech.foyang.pisca.core.domain.husbandry.NoteAppetite
import tech.foyang.pisca.core.domain.husbandry.UndoFed

/** Les gestes de l'éleveur sur un repas : le dire donné, noter l'appétit, et défaire (US-21, US-22). */
public class MealGestures(
    public val feed: MarkFed,
    public val note: NoteAppetite,
    public val undo: UndoFed,
)
