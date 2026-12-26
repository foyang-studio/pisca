package tech.foyang.pisca.app

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.snapshots.SnapshotStateList
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.RouteCodec

/**
 * La pile des écrans ouverts. Un écran n'y est qu'une fois : ouvrir une route déjà dans la pile revient à
 * elle et ferme ce qui était au-dessus. Deux entrées de même clé partageraient leur état, et
 * `NavDisplay` les refuse. [Saver] l'enregistre : elle survit à la recréation et à la mort du processus.
 */
internal class RouteStack(
    routes: List<Route> = emptyList(),
) {
    val routes: SnapshotStateList<Route> = mutableStateListOf<Route>().apply { addAll(routes) }

    val top: Route? get() = routes.lastOrNull()

    fun open(route: Route) {
        val index = routes.indexOfFirst { it.screenKey() == route.screenKey() }
        if (index < 0) {
            routes.add(route)
            return
        }
        routes.removeRange(index + 1, routes.size)
        // Le même écran, avec un autre argument (Apparence sur un autre réglage) : l'écran reste, l'argument suit.
        if (routes[index] != route) routes[index] = route
    }

    /** Ce que fait le retour à la place de l'écran du dessus, tant qu'il a une saisie à ne pas perdre. */
    var holdBack: (() -> Unit)? = null

    /** Le premier écran ne se ferme pas : c'est l'app qui se quitte. */
    fun back() {
        holdBack?.let {
            it()
            return
        }
        if (routes.size > 1) routes.removeAt(routes.lastIndex)
    }

    /**
     * La porte a choisi le premier écran. S'il est déjà à la racine (pile restaurée), rien ne bouge ;
     * sinon la pile repart de lui, sans retour vers l'accueil fini.
     */
    fun resetTo(root: Route) {
        if (routes.firstOrNull() != root) {
            routes.clear()
            routes.add(root)
        }
    }

    operator fun contains(screenKey: Any): Boolean = routes.any { it.screenKey() == screenKey }

    companion object {
        val Saver: Saver<RouteStack, Any> =
            listSaver(
                save = { stack -> stack.routes.map(RouteCodec::encode) },
                restore = { saved -> RouteStack(saved.mapNotNull(RouteCodec::decode)) },
            )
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
