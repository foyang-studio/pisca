package tech.foyang.pisca.app

import androidx.compose.runtime.saveable.SaverScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.core.model.TankId

class RouteStackTest {
    private fun stack(vararg routes: Route) = RouteStack(mapOf(Destination.Today to routes.toList()))

    /** Depuis Aujourd'hui, la rubrique Ferme ouverte par ses Paramètres, puis [above]. */
    private fun farmStack(vararg above: Route) = stack(Route.Today).apply { (farm.toList() + above).forEach(::open) }

    private fun assertRoutes(
        stack: RouteStack,
        vararg expected: Route,
    ) {
        assertEquals(expected.toList(), stack.routes.toList())
        assertEquals(
            stack.routes.size,
            stack.routes
                .map { it.screenKey() }
                .toSet()
                .size,
            "deux entrées de même clé",
        )
    }

    @Test
    fun `ouvrir une route deja dans la pile revient a elle`() {
        val stack = stack(Route.Today, Route.Search, Route.HelpArticle("tank"), Route.HelpArticle("box"))
        stack.open(Route.HelpArticle("tank"))
        assertRoutes(stack, Route.Today, Route.Search, Route.HelpArticle("tank"))
        stack.open(Route.Search)
        assertRoutes(stack, Route.Today, Route.Search)
    }

    @Test
    fun `un double toucher n'ouvre qu'un ecran`() {
        val stack = stack(Route.Today)
        repeat(2) { stack.open(Route.Search) }
        assertRoutes(stack, Route.Today, Route.Search)
    }

    @Test
    fun `Apparence sur un autre reglage reste un seul ecran, et le reglage suit`() {
        val stack = stack(Route.Today)
        listOf(Route.Appearance(SettingKey.Theme), Route.Search, Route.Appearance(SettingKey.Palette)).forEach(stack::open)
        assertRoutes(stack, Route.Settings, Route.Appearance(SettingKey.Palette))
    }

    @Test
    fun `le retour ne ferme pas le premier ecran`() {
        val stack = stack(Route.Today, Route.Search)
        repeat(2) { stack.back() }
        assertRoutes(stack, Route.Today)
    }

    private val farm = arrayOf(Route.Settings, Route.FarmSettings())

    private fun saved(stack: RouteStack) =
        RouteStack.Saver.restore(checkNotNull(with(RouteStack.Saver) { SaverScope { true }.save(stack) }))!!

    @Test
    fun `une saisie en attente retient le retour, et quitter le laisse passer`() {
        val stack = farmStack()
        stack.hold(Route.FarmSettings(), unsaved = true)
        stack.back()
        assertRoutes(stack, *farm)
        assertEquals(RouteStack.Leaving(to = null), stack.leaving)

        stack.stay()
        assertNull(stack.leaving)
        stack.back()
        stack.quit()
        assertRoutes(stack, Route.Settings)
        stack.back()
        assertRoutes(stack, Route.Today)
    }

    @Test
    fun `une route qui fermerait l'ecran retenu y ramene et attend, meme depuis la recherche et apres une recreation`() {
        val stack = farmStack()
        stack.hold(Route.FarmSettings(), unsaved = true)
        stack.open(Route.Search)
        assertNull(stack.leaving)
        stack.back()
        assertRoutes(stack, *farm)
        assertNull(stack.leaving, "fermer la recherche ne perd rien")

        stack.open(Route.Search)
        val again = saved(stack)
        again.open(Route.Settings)
        assertRoutes(again, *farm)
        assertEquals(RouteStack.Leaving(Route.Settings), saved(again).leaving)
        again.quit()
        assertRoutes(again, Route.Settings)
    }

    @Test
    fun `une fois enregistre, plus rien ne retient l'ecran`() {
        val stack = farmStack()
        stack.hold(Route.FarmSettings(), unsaved = true)
        stack.hold(Route.FarmSettings(), unsaved = false)
        stack.back()
        assertRoutes(stack, Route.Settings)
    }

    @Test
    fun `la rubrique Ferme sur un autre reglage reste un seul ecran`() {
        val stack = farmStack(Route.Search)
        stack.open(Route.FarmSettings(SettingKey.Tanks))
        assertRoutes(stack, Route.Settings, Route.FarmSettings(SettingKey.Tanks))
    }

    @Test
    fun `la porte garde une pile restauree de meme racine, et repart sinon`() {
        val restored = stack(Route.Welcome, Route.Search)
        restored.resetTo(Route.Welcome)
        assertRoutes(restored, Route.Welcome, Route.Search)
        restored.resetTo(Route.Today)
        assertRoutes(restored, Route.Today)
    }

    @Test
    fun `la porte qui change de premier ecran leve la retenue et la question en attente`() {
        // La ferme est purgée pendant qu'une correction attend sa réponse : l'accueil revient, sans question.
        val stack = farmStack()
        stack.hold(Route.FarmSettings(), unsaved = true)
        stack.back()
        stack.resetTo(Route.Welcome)
        assertRoutes(stack, Route.Welcome)
        assertNull(stack.leaving)
        assertEquals(listOf<Route>(Route.Settings), stack.routesOf(Destination.Farm).toList(), "l'ancienne ferme reste ouverte derrière")

        // Une nouvelle ferme, plus tard : rien ne retient plus son écran.
        stack.resetTo(Route.Today)
        stack.open(Route.FarmSettings())
        repeat(2) { stack.back() }
        assertRoutes(stack, Route.Today)
    }

    @Test
    fun `chaque destination reste ou on l'a laissee`() {
        val stack = stack(Route.Today, Route.Search)
        stack.select(Destination.Farm)
        assertRoutes(stack, Route.Settings)
        stack.open(Route.Appearance())
        stack.select(Destination.Today)
        assertRoutes(stack, Route.Today, Route.Search)
        stack.select(Destination.Farm)
        assertRoutes(stack, Route.Settings, Route.Appearance())
        stack.select(Destination.Farm)
        assertRoutes(stack, Route.Settings)
    }

    @Test
    fun `le retour passe par Aujourd'hui, la ou on l'a laisse, avant de quitter l'app`() {
        val stack = stack(Route.Today, Route.Search)
        stack.open(Route.FarmSettings())
        assertEquals(listOf(Destination.Today, Destination.Farm), stack.shown)
        repeat(2) { stack.back() }
        assertEquals(listOf(Destination.Today), stack.shown)
        assertRoutes(stack, Route.Today, Route.Search)
    }

    @Test
    fun `changer de destination garde la saisie retenue, sans question`() {
        val stack = farmStack()
        stack.hold(Route.FarmSettings(), unsaved = true)
        stack.select(Destination.Today)
        assertNull(stack.leaving)
        assertRoutes(stack, Route.Today)
        // Ce qui la fermerait, même demandé d'ailleurs, y ramène et attend.
        stack.open(Route.Settings)
        assertRoutes(stack, *farm)
        assertEquals(RouteStack.Leaving(Route.Settings), stack.leaving)
        stack.stay()
        stack.select(Destination.Farm)
        assertEquals(RouteStack.Leaving(Route.Settings), stack.leaving, "revenir au premier écran la fermerait aussi")
    }

    @Test
    fun `le retour qui quitterait l'app ramene a la saisie retenue ailleurs et pose sa question`() {
        val stack = farmStack(Route.Search)
        stack.hold(Route.FarmSettings(), unsaved = true)
        stack.select(Destination.Today)
        stack.open(Route.HelpArticle("today"))
        stack.select(Destination.Today)
        assertRoutes(stack, Route.Today)
        assertNull(stack.leaving)

        val again = saved(stack)
        again.back()
        assertRoutes(again, *farm)
        assertEquals(RouteStack.Leaving(to = null), again.leaving)

        // Rester : la saisie est là. Quitter : elle est abandonnée, et l'app peut se quitter.
        again.stay()
        assertRoutes(again, *farm)
        again.back()
        again.quit()
        assertRoutes(again, Route.Settings)
        again.back()
        assertEquals(listOf(Destination.Today), again.shown)
    }

    @Test
    fun `la meme recherche dans deux destinations fait deux ecrans`() {
        val stack = stack(Route.Today, Route.Search)
        stack.select(Destination.Farm)
        stack.open(Route.Search)
        assertRoutes(stack, Route.Settings, Route.Search)
        val keys = stack.shown.flatMap { at -> stack.routesOf(at).map(at::entryKey) }
        assertEquals(keys.size, keys.toSet().size, "$keys")
        assertTrue(keys.all { it in stack })
        stack.back()
        assertFalse(Destination.Farm.entryKey(Route.Search) in stack)
        assertTrue(Destination.Today.entryKey(Route.Search) in stack)
    }

    @Test
    fun `pendant l'accueil, tout s'ouvre par-dessus lui`() {
        val stack = stack(Route.Welcome)
        stack.select(Destination.Farm)
        assertRoutes(stack, Route.Welcome)
        stack.open(Route.Appearance())
        assertRoutes(stack, Route.Welcome, Route.Appearance())
        stack.back()
        assertRoutes(stack, Route.Welcome)
    }

    @Test
    fun `rien ne s'ouvre sur le refus d'une base trop recente, meme des piles restaurees`() {
        val stack = farmStack()
        stack.hold(Route.FarmSettings(), unsaved = true)
        stack.resetTo(Route.NewerData)
        assertRoutes(stack, Route.NewerData)
        listOf(Route.Today, Route.Settings, Route.Search, Route.Help).forEach(stack::open)
        // Vérifié avant le retour, qui ramènerait à Aujourd'hui et cacherait la faute.
        for (destination in Destination.entries) {
            stack.select(destination)
            assertRoutes(stack, Route.NewerData)
            assertEquals(listOf(Destination.Today), stack.shown)
        }
        stack.back()
        assertRoutes(stack, Route.NewerData)
        assertEquals(listOf(Destination.Today), stack.shown)
    }

    @Test
    fun `les piles enregistrees se relisent identiques`() {
        val stack = stack(Route.Today, Route.HelpArticle("today"))
        listOf(Route.Appearance(SettingKey.TextSize), Route.HelpArticle("appearance")).forEach(stack::open)
        val again = saved(stack)
        assertEquals(Destination.Farm, again.current)
        for (destination in Destination.entries) {
            assertEquals(stack.routesOf(destination).toList(), again.routesOf(destination).toList())
        }
    }

    /** Une mise à jour de l'app peut rouvrir un état écrit par la version d'avant, à une seule pile. */
    @Test
    fun `un etat d'une version a une seule pile ne fait pas tomber l'app`() {
        val old = listOf(arrayListOf("today", "search"), null, null)
        val again = RouteStack.Saver.restore(old)!!
        again.resetTo(Route.Today)
        assertRoutes(again, Route.Today)
    }

    @Test
    fun `dans la liste a cote, un bac remplace l'autre`() {
        val (first, second) = List(2) { Route.TankDetail(TankId.new()) }
        val stack = stack(Route.Today)
        stack.select(Destination.Tanks)
        stack.openOverRoot(first)
        stack.openOverRoot(second)
        assertRoutes(stack, Route.Tanks, second)
        stack.openOverRoot(second)
        assertRoutes(stack, Route.Tanks, second)
    }

    /** Changer de destination ne répond pas à la question : elle se reposera au prochain retour, pas ici. */
    @Test
    fun `changer de destination retire la question en attente, et garde la saisie`() {
        val stack = farmStack()
        stack.hold(Route.FarmSettings(), unsaved = true)
        stack.back()
        assertNotNull(stack.leaving)
        stack.select(Destination.Today)
        assertNull(stack.leaving)
        stack.select(Destination.Farm)
        assertNull(stack.leaving)
        assertEquals(Route.FarmSettings().screenKey(), stack.top?.screenKey())
        stack.back()
        assertNotNull(stack.leaving)
    }
}
