package tech.foyang.pisca.core.data.repository

import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.domain.husbandry.BatchRemainder

/** Les valeurs stockées en base et envoyées au serveur : renommer une constante Kotlin ne les change pas. */
internal val Appetite.code: String
    get() =
        when (this) {
            Appetite.AteFast -> "ate_fast"
            Appetite.Leftover -> "leftover"
            Appetite.Refused -> "refused"
        }

internal val FeedingPace.code: String
    get() =
        when (this) {
            FeedingPace.Normal -> "normal"
            FeedingPace.Economy -> "economy"
        }

internal val RationTable.code: String
    get() =
        when (this) {
            RationTable.Blended -> "blended"
            RationTable.Field -> "field"
        }

internal fun appetiteOf(code: String): Appetite = Appetite.entries.first { it.code == code }

internal fun remainderOf(code: String): BatchRemainder = BatchRemainder.entries.first { it.code == code }

internal fun paceOf(code: String): FeedingPace = FeedingPace.entries.first { it.code == code }

internal fun rationTableOf(code: String): RationTable = RationTable.entries.first { it.code == code }
