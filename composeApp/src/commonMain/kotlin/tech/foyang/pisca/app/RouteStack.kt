package tech.foyang.pisca.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.RouteCodec

/**
 * Les écrans ouverts, une pile par [Destination]. Un écran n'est qu'une fois dans une pile : ouvrir une route qui y est déjà
 * revient à elle et ferme ce qui était au-dessus. Deux entrées de même clé partageraient leur état, et `NavDisplay` les
 * refuse. [Saver] enregistre tout : les piles survivent à la recréation et à la mort du processus.
 *
 * Tant que le premier écran n'est pas Aujourd'hui (l'accueil), il n'y a qu'une pile : tout s'ouvre par-dessus lui. Rien ne
 * s'ouvre sur le refus d'une base trop récente ([Route.NewerData]) : tout autre écran la lirait.
 *
 * Un écran peut être retenu ([hold]) tant qu'il a une saisie à ne pas perdre. Changer de destination ne ferme rien, donc ne
 * demande rien. Ce qui le fermerait, le retour ou une route ouverte par-dessus lui, le ramène au premier plan et attend la
 * réponse : [stay] ou [quit]. Le retour qui quitterait l'app aussi : elle ne se quitte jamais sur une saisie oubliée ailleurs.
 */
internal class RouteStack(
    stacks: Map<Destination, List<Route>> = emptyMap(),
    current: Destination = Destination.Today,
    private var held: String? = null,
    leaving: Leaving? = null,
) {
    /** Ce qui attend la réponse : aller à [to], ou revenir en arrière si `null`. */
    data class Leaving(
        val to: Route?,
    )

    private val stacks =
        Destination.entries.associateWith { destination ->
            val saved = stacks[destination].orEmpty()
            // Le premier écran d'Aujourd'hui vient de la porte (resetTo) ; celui des autres est toujours le même.
            val rooted = destination == Destination.Today || saved.firstOrNull() == destination.root
            mutableStateListOf<Route>().apply { addAll(if (rooted) saved else listOf(destination.root)) }
        }

    var current: Destination by mutableStateOf(current)
        private set

    var leaving: Leaving? by mutableStateOf(leaving)
        private set

    /** Les écrans de la destination courante, du premier à celui qu'on voit. */
    val routes: List<Route> get() = routesOf(current)

    val top: Route? get() = routes.lastOrNull()

    /** Vrai sur le premier écran d'une destination, jamais à l'accueil ni sur le refus d'une base trop récente. */
    val atRoot: Boolean get() = started && routes.size == 1

    /**
     * Ce que le retour traverse, dans l'ordre : on sort toujours par Aujourd'hui. Une saisie retenue ailleurs passe alors
     * derrière lui : il reste un écran où revenir, et le système ne quitte pas l'app.
     */
    val shown: List<Destination>
        get() = if (current == Destination.Today) listOfNotNull(unsaved, current) else listOf(Destination.Today, current)

    /** La destination cachée où une saisie est retenue. */
    private val unsaved: Destination?
        get() = Destination.entries.firstOrNull { at -> at != current && routesOf(at).any { it.screenKey() == held } }

    fun routesOf(destination: Destination): List<Route> = stacks.getValue(destination)

    fun open(route: Route) {
        if (first == Route.NewerData) return
        val destination = if (started) route.destination() ?: current else Destination.Today
        current = destination
        show(route, stacks.getValue(destination))
    }

    /** Ouvre [route] juste au-dessus du premier écran, à la place de ce qui y était : un bac choisi dans la liste à côté. */
    fun openOverRoot(route: Route) {
        if (route.screenKey() == top?.screenKey()) return
        while (routes.size > 1 && top?.screenKey() != held) back()
        open(route)
    }

    private fun show(
        route: Route,
        routes: MutableList<Route>,
    ) {
        val index = routes.indexOfFirst { it.screenKey() == route.screenKey() }
        val kept = routes.indexOfFirst { it.screenKey() == held }
        when {
            index < 0 -> {
                routes.add(route)
            }

            kept > index -> {
                ask(route)
            }

            else -> {
                routes.subList(index + 1, routes.size).clear()
                // Le même écran, avec un autre argument (Apparence sur un autre réglage) : l'écran reste, l'argument suit.
                if (routes[index] != route) routes[index] = route
            }
        }
    }

    /** Ramène l'écran retenu de la destination courante au premier plan ; [to] attend sa réponse. */
    private fun ask(to: Route?) {
        val routes = stacks.getValue(current)
        routes.subList(routes.indexOfFirst { it.screenKey() == held } + 1, routes.size).clear()
        leaving = Leaving(to)
    }

    /** Va à [destination], là où on l'a laissée. Si on y est déjà, revient à son premier écran. */
    fun select(destination: Destination) {
        if (!started) return
        leaving = null
        if (destination == current) open(destination.root) else current = destination
    }

    /**
     * Du premier écran d'une destination, on revient à Aujourd'hui. Celui d'Aujourd'hui ne se ferme pas : l'app se quitte, sauf
     * si une saisie est retenue ailleurs. On y revient alors, et sa question se pose.
     */
    fun back() {
        val routes = stacks.getValue(current)
        val unsaved = unsaved
        when {
            held != null && top?.screenKey() == held -> {
                leaving = Leaving(to = null)
            }

            routes.size > 1 -> {
                routes.removeAt(routes.lastIndex)
            }

            current == Destination.Today && unsaved != null -> {
                current = unsaved
                ask(to = null)
            }

            else -> {
                current = Destination.Today
            }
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
     * La porte a choisi le premier écran. S'il est déjà à la racine (piles restaurées), rien ne bouge ;
     * sinon tout repart de lui, sans retour vers l'accueil fini.
     */
    fun resetTo(root: Route) {
        if (first == root) return
        held = null
        leaving = null
        current = Destination.Today
        for ((destination, routes) in stacks) {
            routes.clear()
            routes.add(if (destination == Destination.Today) root else destination.root)
        }
    }

    operator fun contains(entryKey: Any): Boolean =
        Destination.entries.any { destination -> routesOf(destination).any { destination.entryKey(it) == entryKey } }

    private val first: Route? get() = routesOf(Destination.Today).firstOrNull()

    /** Vrai une fois l'accueil fini, si la base se lit : il y a des destinations où aller. */
    val started: Boolean get() = first == Route.Today

    companion object {
        /** Les piles, chacune derrière le nom de sa destination, la courante, l'écran retenu, puis ce qui attend une réponse. */
        val Saver: Saver<RouteStack, Any> =
            listSaver(
                save = { stack ->
                    listOf(
                        ArrayList(stack.stacks.map { (at, routes) -> ArrayList(listOf(at.name) + routes.map(RouteCodec::encode)) }),
                        stack.current.name,
                        stack.held,
                        stack.leaving?.let { it.to?.let(RouteCodec::encode) ?: BACK },
                    )
                },
                // Un état écrit par une version à une seule pile n'a que trois éléments : l'app repart d'Aujourd'hui.
                restore = { saved -> if (saved.size == SAVED_SIZE) read(saved) else RouteStack() },
            )

        private fun read(saved: List<Any?>): RouteStack {
            val (stacks, current, held, leaving) = saved
            return RouteStack(
                stacks =
                    (stacks as List<*>)
                        .map { it as List<*> }
                        .mapNotNull { stack ->
                            named(stack.first())?.let { it to stack.drop(1).mapNotNull { route -> RouteCodec.decode(route as String) } }
                        }.toMap(),
                current = named(current) ?: Destination.Today,
                held = held as String?,
                leaving = (leaving as String?)?.let { Leaving(if (it == BACK) null else RouteCodec.decode(it)) },
            )
        }

        private fun named(name: Any?): Destination? = Destination.entries.firstOrNull { it.name == name }

        private const val BACK = "back"
        private const val SAVED_SIZE = 4
    }
}

/** L'identité d'un écran dans sa pile. Le réglage mis en évidence n'en fait pas partie. */
internal fun Route.screenKey(): String =
    RouteCodec.encode(
        when (this) {
            is Route.Appearance -> Route.Appearance()
            is Route.FarmSettings -> Route.FarmSettings()
            else -> this
        },
    )

/** L'identité d'un écran dans l'app : la recherche peut être ouverte dans deux destinations, chacune avec sa saisie. */
internal fun Destination.entryKey(route: Route): String = "$name/${route.screenKey()}"
