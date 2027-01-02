package tech.foyang.pisca.feature.help

import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.feature.help.resources.Res
import tech.foyang.pisca.feature.help.resources.help_appearance_brief
import tech.foyang.pisca.feature.help.resources.help_appearance_keywords
import tech.foyang.pisca.feature.help.resources.help_appearance_step1
import tech.foyang.pisca.feature.help.resources.help_appearance_step2
import tech.foyang.pisca.feature.help.resources.help_appearance_step3
import tech.foyang.pisca.feature.help.resources.help_appearance_step4
import tech.foyang.pisca.feature.help.resources.help_appearance_tip
import tech.foyang.pisca.feature.help.resources.help_appearance_title
import tech.foyang.pisca.feature.help.resources.help_box_brief
import tech.foyang.pisca.feature.help.resources.help_box_keywords
import tech.foyang.pisca.feature.help.resources.help_box_step1
import tech.foyang.pisca.feature.help.resources.help_box_step2
import tech.foyang.pisca.feature.help.resources.help_box_tip
import tech.foyang.pisca.feature.help.resources.help_box_title
import tech.foyang.pisca.feature.help.resources.help_farm_brief
import tech.foyang.pisca.feature.help.resources.help_farm_keywords
import tech.foyang.pisca.feature.help.resources.help_farm_step1
import tech.foyang.pisca.feature.help.resources.help_farm_step2
import tech.foyang.pisca.feature.help.resources.help_farm_step3
import tech.foyang.pisca.feature.help.resources.help_farm_tip
import tech.foyang.pisca.feature.help.resources.help_farm_title
import tech.foyang.pisca.feature.help.resources.help_feeding_brief
import tech.foyang.pisca.feature.help.resources.help_feeding_keywords
import tech.foyang.pisca.feature.help.resources.help_feeding_step1
import tech.foyang.pisca.feature.help.resources.help_feeding_step2
import tech.foyang.pisca.feature.help.resources.help_feeding_step3
import tech.foyang.pisca.feature.help.resources.help_feeding_step4
import tech.foyang.pisca.feature.help.resources.help_feeding_tip
import tech.foyang.pisca.feature.help.resources.help_feeding_title
import tech.foyang.pisca.feature.help.resources.help_help_brief
import tech.foyang.pisca.feature.help.resources.help_help_keywords
import tech.foyang.pisca.feature.help.resources.help_help_step1
import tech.foyang.pisca.feature.help.resources.help_help_step2
import tech.foyang.pisca.feature.help.resources.help_help_step3
import tech.foyang.pisca.feature.help.resources.help_help_tip
import tech.foyang.pisca.feature.help.resources.help_help_title
import tech.foyang.pisca.feature.help.resources.help_search_brief
import tech.foyang.pisca.feature.help.resources.help_search_keywords
import tech.foyang.pisca.feature.help.resources.help_search_step1
import tech.foyang.pisca.feature.help.resources.help_search_step2
import tech.foyang.pisca.feature.help.resources.help_search_step3
import tech.foyang.pisca.feature.help.resources.help_search_tip
import tech.foyang.pisca.feature.help.resources.help_search_title
import tech.foyang.pisca.feature.help.resources.help_stocking_brief
import tech.foyang.pisca.feature.help.resources.help_stocking_keywords
import tech.foyang.pisca.feature.help.resources.help_stocking_step1
import tech.foyang.pisca.feature.help.resources.help_stocking_step2
import tech.foyang.pisca.feature.help.resources.help_stocking_step3
import tech.foyang.pisca.feature.help.resources.help_stocking_step4
import tech.foyang.pisca.feature.help.resources.help_stocking_tip
import tech.foyang.pisca.feature.help.resources.help_stocking_title
import tech.foyang.pisca.feature.help.resources.help_tank_brief
import tech.foyang.pisca.feature.help.resources.help_tank_keywords
import tech.foyang.pisca.feature.help.resources.help_tank_step1
import tech.foyang.pisca.feature.help.resources.help_tank_step2
import tech.foyang.pisca.feature.help.resources.help_tank_step3
import tech.foyang.pisca.feature.help.resources.help_tank_tip
import tech.foyang.pisca.feature.help.resources.help_tank_title
import tech.foyang.pisca.feature.help.resources.help_tanks_brief
import tech.foyang.pisca.feature.help.resources.help_tanks_keywords
import tech.foyang.pisca.feature.help.resources.help_tanks_step1
import tech.foyang.pisca.feature.help.resources.help_tanks_step2
import tech.foyang.pisca.feature.help.resources.help_tanks_step3
import tech.foyang.pisca.feature.help.resources.help_tanks_tip
import tech.foyang.pisca.feature.help.resources.help_tanks_title
import tech.foyang.pisca.feature.help.resources.help_today_brief
import tech.foyang.pisca.feature.help.resources.help_today_keywords
import tech.foyang.pisca.feature.help.resources.help_today_step1
import tech.foyang.pisca.feature.help.resources.help_today_step2
import tech.foyang.pisca.feature.help.resources.help_today_step3
import tech.foyang.pisca.feature.help.resources.help_today_tip
import tech.foyang.pisca.feature.help.resources.help_today_title
import tech.foyang.pisca.feature.help.resources.help_update_brief
import tech.foyang.pisca.feature.help.resources.help_update_keywords
import tech.foyang.pisca.feature.help.resources.help_update_step1
import tech.foyang.pisca.feature.help.resources.help_update_step2
import tech.foyang.pisca.feature.help.resources.help_update_tip
import tech.foyang.pisca.feature.help.resources.help_update_title
import tech.foyang.pisca.feature.help.resources.help_welcome_brief
import tech.foyang.pisca.feature.help.resources.help_welcome_keywords
import tech.foyang.pisca.feature.help.resources.help_welcome_step1
import tech.foyang.pisca.feature.help.resources.help_welcome_step2
import tech.foyang.pisca.feature.help.resources.help_welcome_step3
import tech.foyang.pisca.feature.help.resources.help_welcome_step4
import tech.foyang.pisca.feature.help.resources.help_welcome_tip
import tech.foyang.pisca.feature.help.resources.help_welcome_title

/**
 * Le registre de l'aide (composants.md §10 et §11) : chaque écran et chaque réglage livrés y ont leur
 * article. La garde `HelpRulesTest` (konsist) le vérifie ; `HelpArticlesTest` vérifie les renvois.
 */
public object HelpArticles {
    public val all: List<HelpArticle> =
        listOf(
            HelpArticle(
                id = "today",
                topic = HelpTopic.Daily,
                title = Res.string.help_today_title,
                keywords = Res.string.help_today_keywords,
                brief = Res.string.help_today_brief,
                steps = listOf(Res.string.help_today_step1, Res.string.help_today_step2, Res.string.help_today_step3),
                tip = Res.string.help_today_tip,
                screens = setOf(Route.Today::class),
                seeAlso = listOf("search", "welcome"),
            ),
            HelpArticle(
                id = "welcome",
                topic = HelpTopic.Settings,
                title = Res.string.help_welcome_title,
                keywords = Res.string.help_welcome_keywords,
                brief = Res.string.help_welcome_brief,
                steps =
                    listOf(
                        Res.string.help_welcome_step1,
                        Res.string.help_welcome_step2,
                        Res.string.help_welcome_step3,
                        Res.string.help_welcome_step4,
                    ),
                tip = Res.string.help_welcome_tip,
                screens = setOf(Route.Welcome::class),
                seeAlso = listOf("tank", "box"),
            ),
            HelpArticle(
                id = "tank",
                topic = HelpTopic.Tanks,
                title = Res.string.help_tank_title,
                keywords = Res.string.help_tank_keywords,
                brief = Res.string.help_tank_brief,
                steps = listOf(Res.string.help_tank_step1, Res.string.help_tank_step2, Res.string.help_tank_step3),
                tip = Res.string.help_tank_tip,
                // Décrits à l'accueil, corrigés dans Paramètres, Ferme ; leurs écrans propres viennent en M2.
                screens = setOf(Route.Welcome::class),
                seeAlso = listOf("box"),
            ),
            HelpArticle(
                id = "box",
                topic = HelpTopic.Tanks,
                title = Res.string.help_box_title,
                keywords = Res.string.help_box_keywords,
                brief = Res.string.help_box_brief,
                steps = listOf(Res.string.help_box_step1, Res.string.help_box_step2),
                tip = Res.string.help_box_tip,
                // Décrits à l'accueil, corrigés dans Paramètres, Ferme ; leurs écrans propres viennent en M2.
                screens = setOf(Route.Welcome::class),
                seeAlso = listOf("tank"),
            ),
            HelpArticle(
                id = "tanks",
                topic = HelpTopic.Tanks,
                title = Res.string.help_tanks_title,
                keywords = Res.string.help_tanks_keywords,
                brief = Res.string.help_tanks_brief,
                steps = listOf(Res.string.help_tanks_step1, Res.string.help_tanks_step2, Res.string.help_tanks_step3),
                tip = Res.string.help_tanks_tip,
                screens = setOf(Route.Tanks::class, Route.TankDetail::class),
                seeAlso = listOf("stocking", "tank"),
            ),
            HelpArticle(
                id = "stocking",
                topic = HelpTopic.Tanks,
                title = Res.string.help_stocking_title,
                keywords = Res.string.help_stocking_keywords,
                brief = Res.string.help_stocking_brief,
                steps =
                    listOf(
                        Res.string.help_stocking_step1,
                        Res.string.help_stocking_step2,
                        Res.string.help_stocking_step3,
                        Res.string.help_stocking_step4,
                    ),
                tip = Res.string.help_stocking_tip,
                screens = setOf(Route.Stocking::class),
                seeAlso = listOf("tanks", "tank"),
            ),
            HelpArticle(
                id = "feeding",
                topic = HelpTopic.Tanks,
                title = Res.string.help_feeding_title,
                keywords = Res.string.help_feeding_keywords,
                brief = Res.string.help_feeding_brief,
                steps =
                    listOf(
                        Res.string.help_feeding_step1,
                        Res.string.help_feeding_step2,
                        Res.string.help_feeding_step3,
                        Res.string.help_feeding_step4,
                    ),
                tip = Res.string.help_feeding_tip,
                screens = setOf(Route.FeedingMethod::class),
                seeAlso = listOf("tanks", "today"),
            ),
            HelpArticle(
                id = "farm",
                topic = HelpTopic.Settings,
                title = Res.string.help_farm_title,
                keywords = Res.string.help_farm_keywords,
                brief = Res.string.help_farm_brief,
                steps = listOf(Res.string.help_farm_step1, Res.string.help_farm_step2, Res.string.help_farm_step3),
                tip = Res.string.help_farm_tip,
                screens = setOf(Route.Settings::class, Route.FarmSettings::class),
                settings =
                    setOf(
                        SettingKey.FarmName,
                        SettingKey.Country,
                        SettingKey.Species,
                        SettingKey.Cycle,
                        SettingKey.Tanks,
                        SettingKey.MeasuringBox,
                    ),
                seeAlso = listOf("tank", "box", "appearance"),
            ),
            HelpArticle(
                id = "appearance",
                topic = HelpTopic.Settings,
                title = Res.string.help_appearance_title,
                keywords = Res.string.help_appearance_keywords,
                brief = Res.string.help_appearance_brief,
                steps =
                    listOf(
                        Res.string.help_appearance_step1,
                        Res.string.help_appearance_step2,
                        Res.string.help_appearance_step3,
                        Res.string.help_appearance_step4,
                    ),
                tip = Res.string.help_appearance_tip,
                screens = setOf(Route.Appearance::class),
                settings = setOf(SettingKey.Theme, SettingKey.Palette, SettingKey.TypePairing, SettingKey.TextSize),
                seeAlso = listOf("search"),
            ),
            HelpArticle(
                id = "search",
                topic = HelpTopic.Settings,
                title = Res.string.help_search_title,
                keywords = Res.string.help_search_keywords,
                brief = Res.string.help_search_brief,
                steps = listOf(Res.string.help_search_step1, Res.string.help_search_step2, Res.string.help_search_step3),
                tip = Res.string.help_search_tip,
                screens = setOf(Route.Search::class),
                seeAlso = listOf("help", "today"),
            ),
            HelpArticle(
                id = "help",
                topic = HelpTopic.Settings,
                title = Res.string.help_help_title,
                keywords = Res.string.help_help_keywords,
                brief = Res.string.help_help_brief,
                steps = listOf(Res.string.help_help_step1, Res.string.help_help_step2, Res.string.help_help_step3),
                tip = Res.string.help_help_tip,
                screens = setOf(Route.Help::class, Route.HelpArticle::class),
                seeAlso = listOf("search"),
            ),
            HelpArticle(
                id = "update",
                topic = HelpTopic.Settings,
                title = Res.string.help_update_title,
                keywords = Res.string.help_update_keywords,
                brief = Res.string.help_update_brief,
                steps = listOf(Res.string.help_update_step1, Res.string.help_update_step2),
                tip = Res.string.help_update_tip,
                // Cet écran n'a pas de bouton d'aide : l'article se lit une fois l'app à jour, ou sur un autre appareil.
                screens = setOf(Route.NewerData::class),
                seeAlso = listOf("farm"),
            ),
        )

    /** L'article contextuel d'un écran (bouton « ? », CA-05.1). */
    public fun articleFor(route: Route): HelpArticle? = all.firstOrNull { route::class in it.screens }

    /** L'article qui explique un réglage. */
    public fun articleFor(setting: SettingKey): HelpArticle? = all.firstOrNull { setting in it.settings }

    public fun article(id: String): HelpArticle? = all.firstOrNull { it.id == id }
}
