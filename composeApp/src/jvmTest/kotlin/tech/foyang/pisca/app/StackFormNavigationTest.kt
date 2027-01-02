package tech.foyang.pisca.app

import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.TankId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** L'écran d'un lot s'ouvre dans Bacs, au-dessus de la fiche, et une saisie en attente ne se perd pas sans question. */
class StackFormNavigationTest {
    private val tank = Route.TankDetail(TankId.new())
    private val route = Route.Stocking(tank.tankId)
    private val stack =
        RouteStack().apply {
            resetTo(Route.Today)
            open(tank)
        }
    private val navigation = StackFormNavigation(stack, route, onSearch = {}, onHelp = {})

    @Test
    fun `sans saisie, le retour ferme l'ecran`() {
        stack.open(route)
        assertEquals(listOf(Route.Tanks, tank, route), stack.routes)
        navigation.hold(false)
        navigation.back()
        assertEquals(listOf(Route.Tanks, tank), stack.routes)
    }

    @Test
    fun `ouvert depuis une autre partie de l'app, il va dans Bacs`() {
        for (form in listOf(route, Route.FeedingMethod(tank.tankId))) {
            stack.select(Destination.Farm)
            stack.open(form)
            assertEquals(Destination.Tanks, stack.current)
            assertEquals(form, stack.top)
        }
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
        assertEquals(tank, stack.top)
    }

    /** L'écran qui part est encore visible pendant la transition : il ne pose pas la question de l'autre. */
    @Test
    fun `deux saisies en attente, chacune pose sa question`() {
        val other = Route.Stocking(TankId.new())
        val above = StackFormNavigation(stack, other, onSearch = {}, onHelp = {})
        stack.open(route)
        navigation.hold(true)
        stack.open(other)
        above.hold(true)
        stack.open(Route.Tanks)
        assertEquals(listOf(false, true), listOf(navigation.leaving, above.leaving))
        above.quit()
        assertEquals(listOf(true, false), listOf(navigation.leaving, above.leaving))
    }
}
