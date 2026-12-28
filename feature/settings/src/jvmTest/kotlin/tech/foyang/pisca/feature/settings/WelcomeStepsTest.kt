package tech.foyang.pisca.feature.settings

import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankProblem
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.feature.settings.welcome.WelcomeStep
import tech.foyang.pisca.feature.settings.welcome.WelcomeUiState
import tech.foyang.pisca.feature.settings.welcome.backward
import tech.foyang.pisca.feature.settings.welcome.forward
import tech.foyang.pisca.feature.settings.welcome.opened
import tech.foyang.pisca.feature.settings.welcome.problemsHere
import tech.foyang.pisca.feature.settings.welcome.steps
import tech.foyang.pisca.feature.settings.welcome.withNewTank
import tech.foyang.pisca.feature.settings.welcome.withoutOpenTank
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Le chemin de l'accueil, une question par écran : dans quel ordre, et sans jamais rien perdre. */
class WelcomeStepsTest {
    private val cameroon = CountryChoice("CM", "XAF", "fr", "Africa/Douala", "IGS")
    private val clarias = SpeciesChoice("clarias", mapOf("fr" to "Silure"), provisional = false)
    private val start = WelcomeUiState(countries = listOf(cameroon), species = listOf(clarias), countryCode = "CM", speciesId = "clarias")
    private val measured = TankDraft("Bac A", TankType.Pond, TankShape.Round(300, 100))

    private fun WelcomeUiState.walk(count: Int): WelcomeUiState = (1..count).fold(this) { state, _ -> state.forward(emptyList(), "Bac 1") }

    @Test
    fun `une question a reponse unique n'a pas d'ecran, une question a choix en a un`() {
        assertEquals(listOf(WelcomeStep.Farm, WelcomeStep.Cycle, WelcomeStep.Tank, WelcomeStep.Ready), start.steps)
        val choices =
            start.copy(
                countries = listOf(cameroon, cameroon.copy(code = "GA")),
                species = listOf(clarias, clarias.copy(id = "hybride")),
            )
        assertEquals(WelcomeStep.entries.toList(), choices.steps)
    }

    @Test
    fun `le premier bac attend deja sur son ecran, un bac commence n'est pas remplace`() {
        assertEquals(listOf("Bac 1"), start.walk(2).tanks.map { it.name })
        assertEquals(listOf(measured), start.copy(tanks = listOf(measured)).walk(2).tanks)
    }

    @Test
    fun `revenir ne perd rien, meme un bac incomplet`() {
        val tank = start.walk(2).copy(farmName = "Mbouda", tanks = listOf(measured.copy(shape = TankShape.Round(300, 0))))
        val back = tank.backward().backward().backward()
        assertEquals(WelcomeStep.Farm, back.step)
        assertEquals(tank.copy(step = WelcomeStep.Farm), back)
        assertEquals(tank, back.walk(2))
    }

    @Test
    fun `seul un probleme de cet ecran arrete la suite`() {
        val name = listOf(WelcomeProblem.FarmNameTooLong, WelcomeProblem.NoTank)
        val stopped = start.forward(name, "Bac 1")
        assertEquals(WelcomeStep.Farm, stopped.step)
        assertEquals(listOf<WelcomeProblem>(WelcomeProblem.FarmNameTooLong), stopped.problemsHere())
        assertEquals(WelcomeStep.Cycle, start.forward(listOf(WelcomeProblem.NoTank), "Bac 1").step)

        val other = listOf(WelcomeProblem.Tank(1, listOf(TankProblem.DiameterNotPositive)))
        assertEquals(WelcomeStep.Ready, start.walk(2).forward(other, "Bac 1").step)
        val here = listOf(WelcomeProblem.Tank(0, listOf(TankProblem.DiameterNotPositive)))
        assertEquals(WelcomeStep.Tank, start.walk(2).forward(here, "Bac 1").step)
    }

    @Test
    fun `l'ecran suivant ne s'ouvre pas en rouge`() {
        val fixed = start.forward(listOf(WelcomeProblem.FarmNameTooLong), "Bac 1").forward(listOf(WelcomeProblem.NoTank), "Bac 1")
        assertTrue(fixed.problems.isEmpty())
        assertEquals(false, fixed.attempted)
    }

    @Test
    fun `un bac rouvert depuis la fin y ramene, et le retour de la fin remonte les questions`() {
        val ready = start.copy(tanks = listOf(measured)).walk(3)
        assertEquals(WelcomeStep.Ready, ready.step)
        assertEquals(ready, ready.opened(0).backward())
        assertEquals(listOf(WelcomeStep.Tank, WelcomeStep.Cycle), listOf(ready.backward().step, ready.backward().backward().step))
        // Rouvert, gardé, puis retour : pas de va-et-vient entre la fin et le bac.
        assertEquals(
            WelcomeStep.Cycle,
            ready
                .opened(0)
                .forward(emptyList(), "Bac 1")
                .backward()
                .backward()
                .step,
        )
    }

    @Test
    fun `un second bac s'ajoute et se retire, le dernier reste`() {
        val two = start.copy(tanks = listOf(measured)).walk(3).withNewTank("Bac 2")
        assertEquals(1, two.tankIndex)
        assertEquals(listOf("Bac A", "Bac 2"), two.tanks.map { it.name })
        assertEquals(two.tanks, two.backward().tanks)

        val one = two.withoutOpenTank()
        assertEquals(WelcomeStep.Ready, one.step)
        assertEquals(listOf(measured), one.tanks)
        assertEquals(one.opened(0), one.opened(0).withoutOpenTank())
    }
}
