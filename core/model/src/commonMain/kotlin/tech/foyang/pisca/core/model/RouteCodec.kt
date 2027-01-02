package tech.foyang.pisca.core.model

/**
 * L'écriture stable d'une route, pour enregistrer la pile de navigation quand le système détruit l'app
 * puis la rouvre. Un `when` exhaustif : une route ajoutée sans écriture ne compile pas.
 */
public object RouteCodec {
    public fun encode(route: Route): String =
        when (route) {
            Route.Today -> TODAY
            Route.Welcome -> WELCOME
            Route.NewerData -> NEWER_DATA
            Route.Settings -> SETTINGS
            is Route.FarmSettings -> listOfNotNull(FARM_SETTINGS, route.highlight?.name).joinToString(SEPARATOR)
            is Route.Appearance -> listOfNotNull(APPEARANCE, route.highlight?.name).joinToString(SEPARATOR)
            Route.Tanks -> TANKS
            is Route.TankDetail -> TANK_DETAIL + SEPARATOR + route.tankId.value
            is Route.Stocking -> STOCKING + SEPARATOR + route.tankId.value
            is Route.FeedingMethod -> FEEDING_METHOD + SEPARATOR + route.tankId.value
            Route.Search -> SEARCH
            Route.Help -> HELP
            is Route.HelpArticle -> HELP_ARTICLE + SEPARATOR + route.id
        }

    /** `null` si la route n'existe plus dans cette version de l'app : la pile se rouvre sans elle. */
    public fun decode(text: String): Route? {
        val argument = text.substringAfter(SEPARATOR, "")
        return when (text.substringBefore(SEPARATOR)) {
            TODAY -> Route.Today
            WELCOME -> Route.Welcome
            NEWER_DATA -> Route.NewerData
            SETTINGS -> Route.Settings
            FARM_SETTINGS -> Route.FarmSettings(setting(argument))
            APPEARANCE -> Route.Appearance(setting(argument))
            TANKS -> Route.Tanks
            TANK_DETAIL -> tank(argument)?.let(Route::TankDetail)
            STOCKING -> tank(argument)?.let(Route::Stocking)
            FEEDING_METHOD -> tank(argument)?.let(Route::FeedingMethod)
            SEARCH -> Route.Search
            HELP -> Route.Help
            HELP_ARTICLE -> argument.takeIf { it.isNotEmpty() }?.let(Route::HelpArticle)
            else -> null
        }
    }

    private fun setting(name: String): SettingKey? = SettingKey.entries.firstOrNull { it.name == name }

    /** Un identifiant abîmé ne rouvre pas un écran sur un autre bac. */
    private fun tank(id: String): TankId? = runCatching { TankId.of(id) }.getOrNull()

    private const val SEPARATOR = ":"
    private const val TODAY = "today"
    private const val WELCOME = "welcome"
    private const val NEWER_DATA = "newer-data"
    private const val SETTINGS = "settings"
    private const val FARM_SETTINGS = "farm-settings"
    private const val APPEARANCE = "appearance"
    private const val TANKS = "tanks"
    private const val TANK_DETAIL = "tank"
    private const val STOCKING = "stocking"
    private const val FEEDING_METHOD = "feeding"
    private const val SEARCH = "search"
    private const val HELP = "help"
    private const val HELP_ARTICLE = "help-article"
}
