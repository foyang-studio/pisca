package tech.foyang.pisca.core.model

/** Clés de navigation : une feature n'en ouvre une autre que par elles (règle R3, modules.md §3). */
public sealed interface Route {
    /** Le premier écran du jour, atteint seulement avec une ferme et un bac (CA-01.5). */
    public data object Today : Route

    /** L'accueil de configuration (E1, US-01 à US-03). */
    public data object Welcome : Route

    /** Le refus d'une base plus récente que l'app : rien d'autre ne s'ouvre. */
    public data object NewerData : Route

    /** Les paramètres et leurs rubriques : la ferme, l'apparence (E1). */
    public data object Settings : Route

    /**
     * La rubrique Ferme : tout ce que l'accueil a demandé se corrige ici (CA-01.1, ENF-8.4).
     *
     * @property highlight le réglage à mettre en évidence quand la recherche y mène (CA-04.2).
     */
    public data class FarmSettings(
        val highlight: SettingKey? = null,
    ) : Route

    /**
     * La rubrique Apparence (composants.md §12).
     *
     * @property highlight le réglage à mettre en évidence quand la recherche y mène (CA-04.2).
     */
    public data class Appearance(
        val highlight: SettingKey? = null,
    ) : Route

    /** Les bacs de la ferme, chacun avec son lot en cours. */
    public data object Tanks : Route

    /** La fiche d'un bac : son lot, ses repas, ses derniers événements. */
    public data class TankDetail(
        val tankId: TankId,
    ) : Route

    /** Mettre un lot dans un bac : un nouveau, ou un lot déjà en cours (US-10, US-11). */
    public data class Stocking(
        val tankId: TankId,
    ) : Route

    /** La méthode d'alimentation d'un bac : ses heures, ses quantités (US-29). */
    public data class FeedingMethod(
        val tankId: TankId,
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
