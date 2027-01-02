package tech.foyang.pisca.app

import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.TankId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** L'écran d'un lot s'ouvre là où l'on est, et une saisie en attente ne se perd pas sans question. */
class StackStockingNavigationTest {
    private val route = Route.Stocking(TankId.new())
    private val stack = RouteStack().apply { resetTo(Route.Today) }
    private val navigation = StackStockingNavigation(stack, route, onSearch = {}, onHelp = {})

    @Test
    fun `sans saisie, le retour ferme l'ecran`() {
        stack.open(route)
        assertEquals(listOf(Route.Today, route), stack.routes)
        navigation.hold(false)
        navigation.back()
        assertEquals(listOf<Route>(Route.Today), stack.routes)
    }

    @Test
    fun `avec une saisie, le retour pose la question, et chaque reponse est suivie`() {
        stack.open(route)
        navigation.hold(true)
        navigation.back()
        assertTrue(navigation.leaving)
        navigation.stay()
        assertFalse(navigation.leaving)
        assertEquals(route, stack.top)
        navigation.back()
        navigation.quit()
        assertEquals(Route.Today, stack.top)
    }
}
