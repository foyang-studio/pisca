package tech.foyang.pisca.core.model

/** Clés de navigation : une feature n'en ouvre une autre que par elles (règle R3, modules.md §3). */
public sealed interface Route {
    /** Le premier écran du jour, atteint seulement avec une ferme et un bac (CA-01.5). */
    public data object Today : Route

    /** L'accueil de configuration (E1, US-01 à US-03). */
    public data object Welcome : Route

    /**
     * La rubrique Apparence (composants.md §12).
     *
     * @property highlight le réglage à mettre en évidence quand la recherche y mène (CA-04.2).
     */
    public data class Appearance(
        val highlight: SettingKey? = null,
    ) : Route

    /** La recherche unique (composants.md §9). */
    public data object Search : Route

    /** La rubrique Aide, par tâche (CA-05.2). */
    public data object Help : Route

    /** Un article d'aide, par son identifiant stable. */
    public data class HelpArticle(
        val id: String,
    ) : Route
}
