package tech.foyang.pisca.core.domain.engine.meal

import tech.foyang.pisca.core.model.Money

/** L'aliment économisé par semaine, en grammes et en argent (CA-23.1). */
public data class FeedSaving(
    val grams: Long,
    val value: Money,
)
