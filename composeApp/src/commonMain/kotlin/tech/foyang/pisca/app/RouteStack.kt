package tech.foyang.pisca.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.RouteCodec

/**
 * La pile des écrans ouverts. Un écran n'y est qu'une fois : ouvrir une route déjà dans la pile revient à
 * elle et ferme ce qui était au-dessus. Deux entrées de même clé partageraient leur état, et
 * `NavDisplay` les refuse. [Saver] l'enregistre : elle survit à la recréation et à la mort du processus.
 *
 * Un écran peut être retenu ([hold]) tant qu'il a une saisie à ne pas perdre. Ce qui le fermerait, le retour ou une route
 * ouverte par-dessus lui, le ramène alors au premier plan et attend la réponse : [stay] ou [quit].
 */
internal class RouteStack(
    routes: List<Route> = emptyList(),
    private var held: String? = null,
    leaving: Leaving? = null,
) {
    /** Ce qui attend la réponse : aller à [to], ou revenir en arrière si `null`. */
    data class Leaving(
        val to: Route?,
    )

    val routes: SnapshotStateList<Route> = mutableStateListOf<Route>().apply { addAll(routes) }

    val top: Route? get() = routes.lastOrNull()

    var leaving: Leaving? by mutableStateOf(leaving)
        private set

    fun open(route: Route) {
        val index = routes.indexOfFirst { it.screenKey() == route.screenKey() }
        if (index < 0) {
            routes.add(route)
            return
        }
        val kept = routes.indexOfFirst { it.screenKey() == held }
        if (kept > index) {
            routes.removeRange(kept + 1, routes.size)
            leaving = Leaving(route)
            return
        }
        routes.removeRange(index + 1, routes.size)
        // Le même écran, avec un autre argument (Apparence sur un autre réglage) : l'écran reste, l'argument suit.
        if (routes[index] != route) routes[index] = route
    }

    /** Le premier écran ne se ferme pas : c'est l'app qui se quitte. */
    fun back() {
        if (held != null && top?.screenKey() == held) {
            leaving = Leaving(to = null)
        } else if (routes.size > 1) {
            routes.removeAt(routes.lastIndex)
        }
    }

    /** L'écran [screen] a, ou n'a plus, une saisie à ne pas perdre. Sans rien à perdre, ce qui attendait a lieu. */
    fun hold(
        screen: Route,
        unsaved: Boolean,
    ) {
        if (unsaved) {
            held = screen.screenKey()
        } else if (held == screen.screenKey()) {
            quit()
        }
    }

    fun stay() {
        leaving = null
    }

    /** La saisie est abandonnée, ou enregistrée : l'écran n'est plus retenu, et ce qui attendait a lieu. */
    fun quit() {
        val waiting = leaving
        held = null
        leaving = null
        when {
            waiting == null -> Unit
            waiting.to == null -> back()
            else -> open(waiting.to)
        }
    }

    /**
     * La porte a choisi le premier écran. S'il est déjà à la racine (pile restaurée), rien ne bouge ;
     * sinon la pile repart de lui, sans retour vers l'accueil fini.
     */
    fun resetTo(root: Route) {
        if (routes.firstOrNull() != root) {
            held = null
            leaving = null
            routes.clear()
            routes.add(root)
        }
    }

    operator fun contains(screenKey: Any): Boolean = routes.any { it.screenKey() == screenKey }

    companion object {
        /** Les routes, l'écran retenu, puis ce qui attend une réponse : rien, le retour, ou une route. */
        val Saver: Saver<RouteStack, Any> =
            listSaver(
                save = { stack ->
                    listOf(
                        ArrayList(stack.routes.map(RouteCodec::encode)),
                        stack.held,
                        stack.leaving?.let { it.to?.let(RouteCodec::encode) ?: BACK },
                    )
                },
                restore = { (routes, held, leaving) ->
                    RouteStack(
                        routes = (routes as List<*>).mapNotNull { RouteCodec.decode(it as String) },
                        held = held as String?,
                        leaving = (leaving as String?)?.let { Leaving(if (it == BACK) null else RouteCodec.decode(it)) },
                    )
                },
            )

        private const val BACK = "back"
    }
}

/** L'identité d'un écran dans la pile. Le réglage mis en évidence n'en fait pas partie. */
internal fun Route.screenKey(): String =
    RouteCodec.encode(
        when (this) {
            is Route.Appearance -> Route.Appearance()
            is Route.FarmSettings -> Route.FarmSettings()
            else -> this
        },
    )
