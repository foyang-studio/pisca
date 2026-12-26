package tech.foyang.pisca.core.domain.engine

/** Ce qu'il manque pour connaître un résultat ; l'écran dit quoi compter, peser ou saisir. */
public enum class Missing {
    /** Le nombre de poissons (CA-10.6). */
    FishCount,

    /** Le poids moyen, pesé ou lu sur la courbe (CA-29.5). */
    MeanWeight,

    /** Le poids de l'unité de mesure de l'éleveur (CA-29.3). */
    UnitWeight,
}
