package tech.foyang.pisca.feature.stocking

/** Ce que l'écran d'un lot demande à la navigation de l'app. */
public interface StockingNavigation {
    /** Quelque chose va fermer l'écran alors que la saisie n'est pas enregistrée : l'écran pose la question. */
    public val leaving: Boolean

    public fun back()

    public fun search()

    public fun help()

    /** Dit si une saisie serait perdue. Tant que c'est vrai, rien ne ferme l'écran sans passer par [leaving]. */
    public fun hold(unsaved: Boolean)

    public fun stay()

    /** L'éleveur quitte sans enregistrer : ce qui devait fermer l'écran a lieu. */
    public fun quit()
}
