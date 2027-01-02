package tech.foyang.pisca.app

import tech.foyang.pisca.core.model.Route

/**
 * Les grandes parties de l'app. Chacune garde sa pile d'écrans et reste où on l'a laissée. Une partie n'est ajoutée que quand
 * elle marche (ENF-0) : Bacs vient avec sa liste, Argent avec M3.
 *
 * @property root son premier écran.
 */
internal enum class Destination(
    val root: Route,
) {
    Today(Route.Today),
    Farm(Route.Settings),
}

/** La partie de l'app où cet écran s'ouvre toujours ; `null` s'il s'ouvre là où l'on est, comme la recherche et l'aide. */
internal fun Route.destination(): Destination? =
    when (this) {
        Route.Today -> Destination.Today
        Route.Settings, is Route.FarmSettings, is Route.Appearance -> Destination.Farm
        Route.Welcome, Route.NewerData, Route.Search, Route.Help, is Route.HelpArticle, is Route.Stocking -> null
    }
