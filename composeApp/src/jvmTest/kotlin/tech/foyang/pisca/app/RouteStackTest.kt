package tech.foyang.pisca.app

import androidx.compose.runtime.saveable.SaverScope
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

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

    private val farm = arrayOf(Route.Today, Route.Settings, Route.FarmSettings())

    private fun saved(stack: RouteStack) =
        RouteStack.Saver.restore(checkNotNull(with(RouteStack.Saver) { SaverScope { true }.save(stack) }))!!

    @Test
    fun `une saisie en attente retient le retour, et quitter le laisse passer`() {
        val stack = stack(*farm)
        stack.hold(Route.FarmSettings(), unsaved = true)
        stack.back()
        assertRoutes(stack, *farm)
        assertEquals(RouteStack.Leaving(to = null), stack.leaving)

        stack.stay()
        assertNull(stack.leaving)
        stack.back()
        stack.quit()
        assertRoutes(stack, Route.Today, Route.Settings)
        stack.back()
        assertRoutes(stack, Route.Today)
    }

    @Test
    fun `une route qui fermerait l'ecran retenu y ramene et attend, meme depuis la recherche et apres une recreation`() {
        val stack = stack(*farm)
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
        assertRoutes(again, Route.Today, Route.Settings)
    }

    @Test
    fun `une fois enregistre, plus rien ne retient l'ecran`() {
        val stack = stack(*farm)
        stack.hold(Route.FarmSettings(), unsaved = true)
        stack.hold(Route.FarmSettings(), unsaved = false)
        stack.back()
        assertRoutes(stack, Route.Today, Route.Settings)
    }

    @Test
    fun `la rubrique Ferme sur un autre reglage reste un seul ecran`() {
        val stack = stack(*farm, Route.Search)
        stack.open(Route.FarmSettings(SettingKey.Tanks))
        assertRoutes(stack, Route.Today, Route.Settings, Route.FarmSettings(SettingKey.Tanks))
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
        val stack = stack(*farm)
        stack.hold(Route.FarmSettings(), unsaved = true)
        stack.back()
        stack.resetTo(Route.Welcome)
        assertRoutes(stack, Route.Welcome)
        assertNull(stack.leaving)

        // Une nouvelle ferme, plus tard : rien ne retient plus son écran.
        stack.resetTo(Route.Today)
        stack.open(Route.FarmSettings())
        stack.back()
        assertRoutes(stack, Route.Today)
    }

    @Test
    fun `la pile enregistree se relit identique`() {
        val stack = stack(Route.Today, Route.Appearance(SettingKey.TextSize), Route.HelpArticle("appearance"))
        val saved = with(RouteStack.Saver) { SaverScope { true }.save(stack) }
        assertRoutes(RouteStack.Saver.restore(checkNotNull(saved))!!, *stack.routes.toTypedArray())
    }
}
