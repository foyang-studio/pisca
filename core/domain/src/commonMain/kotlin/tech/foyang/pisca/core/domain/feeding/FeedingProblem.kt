package tech.foyang.pisca.core.domain.feeding

/** Ce qui empêche d'enregistrer une méthode. Une méthode sans nombre connu n'en est pas un : elle attend (CA-29.5). */
public enum class FeedingProblem {
    NoMeal,
    PercentMissing,
    PercentOutOfRange,
    QuantityMissing,
}
