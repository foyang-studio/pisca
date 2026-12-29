package tech.foyang.pisca.core.domain.stocking

/** Ce qu'il faut corriger avant d'enregistrer : l'écran le dit au bon endroit. Rien d'inconnu n'est un problème. */
public enum class StockingProblem {
    DateMissing,
    DateInFuture,

    /** « Je connais le nombre de départ », sans ce nombre. */
    StartCountMissing,
    StartCountZero,

    /** « À peu près », sans les deux bornes. */
    RangeIncomplete,
    RangeReversed,
    StockedWeightZero,
    MeanWeightZero,
    TargetWeightZero,

    /** Un montant vendu, sans nombre ni kilos. */
    SaleWithoutQuantity,

    /** Des sacs sans leur prix, ou un prix sans nombre de sacs : la dépense serait fausse. */
    BagsIncomplete,

    /** Plus de morts et de vendus que de départ, quand l'effectif s'en déduit (PRD §4). */
    MoreGoneThanStocked,
}
