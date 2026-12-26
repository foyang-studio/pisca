package tech.foyang.pisca.core.domain.engine.meal

/** Ce que le plan de repas signale en plus des quantités. */
public enum class MealPlanSignal {
    /** Pas de relevé d'eau ce jour : la température par défaut a servi (CA-20.4). */
    AssumedTemperature,

    /** « N'a pas mangé » noté aujourd'hui : carte « eau ou santé » (CA-22.3). */
    RefusedToday,

    /** « N'a pas mangé » noté la veille : la ration d'aujourd'hui est réduite (CA-22.3). */
    ReducedAfterRefusal,
}
