package tech.foyang.pisca.core.domain.engine.meal

import tech.foyang.pisca.core.model.species.FeedingMode

/** Les questions de « Je ne sais pas », dans l'ordre ; le premier « oui » décide de [method] (CA-29.4). */
public enum class AdviceQuestion(
    public val method: FeedingMode,
) {
    /** « Restes-tu voir les poissons manger ? » */
    WatchesThemEat(FeedingMode.Satiety),

    /** « Connais-tu leur nombre, même à peu près ? » */
    KnowsTheirNumber(FeedingMode.Calculated),

    /** « Donnes-tu toujours la même quantité ? » */
    GivesTheSameQuantity(FeedingMode.OwnQuantities),
}
