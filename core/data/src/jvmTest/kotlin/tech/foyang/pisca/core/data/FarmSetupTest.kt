package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.domain.tank.InvalidTankException
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.tank.TankProblem
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** L'accueil et les bacs sur une vraie base : tout ou rien, et chaque écriture laisse son outbox. */
class FarmSetupTest {
    private val base = TestBase()

    private fun draft(vararg tanks: TankDraft) =
        FarmDraft(
            name = "  Audrey Aqua Fish ",
            countryCode = "CM",
            timeZone = "Africa/Douala",
            speciesId = "clarias-gariepinus",
            cycleStarted = true,
            measuringBoxGrams = 180,
            tanks = tanks.toList(),
        )

    @Test
    fun `l'accueil ecrit la ferme et ses bacs, relus tels quels`() =
        runTest {
            val farm =
                base.setup.complete(
                    draft(
                        TankDraft("Bac A", TankType.Tarp, TankShape.Rectangular(200, 200, 100)),
                        TankDraft("Bac B", TankType.Concrete, TankShape.Round(200, 100)),
                    ),
                )
            assertEquals("Audrey Aqua Fish", farm.name)
            assertEquals(farm, base.farms.farm(farm.id))
            assertEquals("clarias-gariepinus", farm.speciesId)
            assertEquals(true, farm.cycleStarted)
            assertEquals(180, farm.measuringBoxGrams)
            val tanks = base.tanks.tanks(farm.id)
            assertEquals(listOf("Bac A" to 4_000L, "Bac B" to 3_142L), tanks.map { it.name to it.volumeLiters })
            assertEquals(TankShape.Round(200, 100), tanks[1].shape)
            // La ferme, la boîte et son poids, les deux bacs.
            assertEquals(5, base.count("outbox"))
        }

    @Test
    fun `un bac hors bornes annule tout l'accueil`() =
        runTest {
            val error =
                assertFailsWith<InvalidTankException> {
                    base.setup.complete(
                        draft(
                            TankDraft("Bac A", TankType.Tarp, TankShape.Known(4_000)),
                            TankDraft("Bac géant", TankType.Pond, TankShape.Rectangular(10_000, 10_000, 200)),
                        ),
                    )
                }
            assertEquals(listOf(TankProblem.VolumeTooLarge), error.problems)
            assertEquals(0, base.count("farm"))
            assertEquals(0, base.count("tank"))
            assertEquals(0, base.count("outbox"))
        }

    @Test
    fun `un accueil sans bac est refuse`() =
        runTest {
            assertFailsWith<IllegalArgumentException> { base.setup.complete(draft()) }
            assertEquals(0, base.count("farm"))
        }

    @Test
    fun `un bac ajoute plus tard est relu avec son volume et sa forme`() =
        runTest {
            val farm = base.farms.create("Ferme A", "CM", "Africa/Douala")
            val tank = base.tanks.add(farm.id, TankDraft(" Bac du fond ", TankType.Plastic, TankShape.Rectangular(150, 100, 80)))
            assertEquals("Bac du fond", tank.name)
            assertEquals(1_200, tank.volumeLiters)
            assertEquals(listOf(tank), base.tanks.tanks(farm.id))
            assertFailsWith<InvalidTankException> { base.tanks.add(farm.id, TankDraft("Vide", TankType.Cage, TankShape.Round(0, 100))) }
            assertEquals(1, base.count("tank"))
        }
}
