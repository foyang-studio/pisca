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
            is Route.Appearance -> listOfNotNull(APPEARANCE, route.highlight?.name).joinToString(SEPARATOR)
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
            APPEARANCE -> Route.Appearance(SettingKey.entries.firstOrNull { it.name == argument })
            SEARCH -> Route.Search
            HELP -> Route.Help
            HELP_ARTICLE -> argument.takeIf { it.isNotEmpty() }?.let(Route::HelpArticle)
            else -> null
        }
    }

    private const val SEPARATOR = ":"
    private const val TODAY = "today"
    private const val WELCOME = "welcome"
    private const val APPEARANCE = "appearance"
    private const val SEARCH = "search"
    private const val HELP = "help"
    private const val HELP_ARTICLE = "help-article"
}
