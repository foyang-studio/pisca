package tech.foyang.pisca.feature.settings.farm

/** Ce que la rubrique Ferme demande à la navigation de l'app. */
public interface FarmSettingsNavigation {
    public fun back()

    public fun search()

    public fun help()

    /**
     * Tant qu'une correction n'est pas enregistrée, le retour (bouton ou geste) appelle [instead] au lieu de
     * fermer l'écran ; `null` lui rend son sens.
     */
    public fun holdBack(instead: (() -> Unit)?)
}
