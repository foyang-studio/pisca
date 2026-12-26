package tech.foyang.pisca.app

import androidx.compose.runtime.saveable.SaverScope
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import kotlin.test.Test
import kotlin.test.assertEquals

class RouteStackTest {
    private fun stack(vararg routes: Route) = RouteStack(routes.toList())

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
        val stack = stack(Route.Today, Route.Appearance(SettingKey.Theme), Route.Search)
        stack.open(Route.Appearance(SettingKey.Palette))
        assertRoutes(stack, Route.Today, Route.Appearance(SettingKey.Palette))
    }

    @Test
    fun `le retour ne ferme pas le premier ecran`() {
        val stack = stack(Route.Today, Route.Search)
        repeat(2) { stack.back() }
        assertRoutes(stack, Route.Today)
    }

    @Test
    fun `une saisie en attente retient le retour, jusqu'a ce qu'on la lache`() {
        val stack = stack(Route.Today, Route.Settings, Route.FarmSettings())
        var asked = 0
        stack.holdBack = { asked++ }
        stack.back()
        assertRoutes(stack, Route.Today, Route.Settings, Route.FarmSettings())
        assertEquals(1, asked)
        stack.holdBack = null
        stack.back()
        assertRoutes(stack, Route.Today, Route.Settings)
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
    fun `la pile enregistree se relit identique`() {
        val stack = stack(Route.Today, Route.Appearance(SettingKey.TextSize), Route.HelpArticle("appearance"))
        val saved = with(RouteStack.Saver) { SaverScope { true }.save(stack) }
        assertRoutes(RouteStack.Saver.restore(checkNotNull(saved))!!, *stack.routes.toTypedArray())
    }
}
