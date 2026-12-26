package tech.foyang.pisca.feature.settings.farm

/** Ce que la rubrique Ferme demande à la navigation de l'app. */
public interface FarmSettingsNavigation {
    /** Quelque chose va fermer l'écran alors qu'une correction n'est pas enregistrée : l'écran pose la question. */
    public val leaving: Boolean

    public fun back()

    public fun search()

    public fun help()

    /**
     * Dit si une correction n'est pas enregistrée. Tant que c'est vrai, rien ne ferme l'écran sans passer par [leaving],
     * même depuis un écran ouvert par-dessus lui.
     */
    public fun hold(unsaved: Boolean)

    /** L'utilisatrice reste : la correction attend toujours. */
    public fun stay()

    /** L'utilisatrice quitte sans enregistrer : ce qui devait fermer l'écran a lieu. */
    public fun quit()
}
