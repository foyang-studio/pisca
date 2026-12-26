package tech.foyang.pisca.core.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tech.foyang.pisca.core.data.farm.RoomActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.farm.ReadFarmName
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.InvalidWelcomeException
import tech.foyang.pisca.core.domain.welcome.ResolveStart
import tech.foyang.pisca.core.domain.welcome.StartDestination
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/**
 * Le test de chaîne de M1 (tests.md §2.1) : base vide, aucune doublure. Les
 * vrais dépôts et les vrais cas d'usage, de l'accueil jusqu'à ce que lit l'écran suivant. Chaque
 * étape est vérifiée sur ce que lit l'étape d'après, jamais sur ce qu'elle vient d'écrire.
 */
class WelcomeChainTest {
    private val base = TestBase()

    /** La ferme active comme l'app l'ouvre ; une nouvelle instance sur la même base simule une relance. */
    private fun active(scope: CoroutineScope) = RoomActiveFarm(base.db, base.writer, scope)

    @Test
    fun `de la base vide a l'ecran Aujourd'hui, puis apres une relance`() =
        runTest {
            val job = Job()
            val scope = CoroutineScope(coroutineContext + job)
            val active = active(scope)
            val start = ResolveStart(active, base.tanks)
            val welcome = CompleteWelcome(base.setup)

            // 1. Base vide : la porte ouvre l'accueil, jamais Aujourd'hui (CA-01.5), et le splash n'a pas de nom (CA-00.1).
            assertEquals(StartDestination.Welcome, start.destination.first { it != StartDestination.Loading })
            assertNull(ReadFarmName(active, base.farms)())

            // 2. Un accueil incomplet n'écrit rien : la porte reste sur l'accueil.
            val incomplete =
                FarmDraft(
                    " Audrey Aqua Fish ",
                    "CM",
                    "Africa/Douala",
                    "clarias-gariepinus",
                    cycleStarted = true,
                    measuringBoxGrams = 0,
                    tanks = emptyList(),
                )
            val refused = assertFailsWith<InvalidWelcomeException> { welcome(incomplete) }
            assertEquals(listOf(WelcomeProblem.NoTank, WelcomeProblem.MeasuringBoxNotPositive), refused.problems)
            assertEquals(0, base.count("farm"))
            assertEquals(StartDestination.Welcome, start.destination.first { it != StartDestination.Loading })

            // 3. L'accueil complet : ce que lit la porte, c'est la ferme rendue active.
            val farm =
                welcome(
                    incomplete.copy(
                        measuringBoxGrams = 180,
                        tanks = listOf(TankDraft("Bac A", TankType.Tarp, TankShape.Rectangular(200, 200, 100), FeedingMode.Calculated)),
                    ),
                )
            assertEquals(StartDestination.Today(farm.id), start.destination.first { it is StartDestination.Today })

            // 4. Ce que liront Aujourd'hui et les rations : la ferme, son espèce, sa boîte, son bac, son volume et son mode.
            val todayFarm = (start.destination.first() as StartDestination.Today).farmId
            val read = checkNotNull(base.farms.farm(todayFarm))
            assertEquals(listOf("Audrey Aqua Fish", "CM", "clarias-gariepinus"), listOf(read.name, read.countryCode, read.speciesId))
            assertEquals(180, read.measuringBoxGrams)
            assertEquals(true, read.cycleStarted)
            val tank = base.tanks.tanks(todayFarm).single()
            assertEquals(TankType.Tarp, tank.type)
            assertEquals(TankShape.Rectangular(200, 200, 100), tank.shape)
            assertEquals(4_000L, tank.volumeLiters)
            assertEquals(FeedingMode.Calculated, tank.feedingMode)

            // 5. L'outbox porte la ferme puis le bac entier : c'est ce que le serveur recevra (M6).
            val outbox = base.db.outboxDao().forScope("farm:${todayFarm.value}")
            assertEquals(listOf("farm", "feeding_unit", "unit_weight_event", "tank"), outbox.map { it.entityType })
            val sent = Json.parseToJsonElement(outbox.last().payload).jsonObject
            assertEquals(
                listOf("tarp", "rectangular", "200", "200", "100", "4000", "calculated"),
                listOf("type", "shape", "lengthCm", "widthCm", "waterDepthCm", "volumeLiters", "feedingMode").map {
                    sent.getValue(it).jsonPrimitive.content
                },
            )
            job.cancelAndJoin()

            // 6. Relance : nouvelle ferme active sur la même base, la porte rouvre Aujourd'hui sans accueil.
            val again = Job()
            val relaunchScope = CoroutineScope(coroutineContext + again)
            val relaunched = active(relaunchScope)
            assertEquals(
                StartDestination.Today(farm.id),
                ResolveStart(relaunched, base.tanks).destination.first { it != StartDestination.Loading },
            )
            // 7. Le splash du lancement suivant lit le nom donné à l'accueil (CA-00.1).
            assertEquals("Audrey Aqua Fish", ReadFarmName(relaunched, base.farms)())
            again.cancelAndJoin()
        }

    @Test
    fun `un accueil sans nom laisse le splash vide, au lancement suivant aussi`() =
        runTest {
            val job = Job()
            val scope = CoroutineScope(coroutineContext + job)
            val active = active(scope)
            val farm =
                CompleteWelcome(base.setup)(
                    FarmDraft(
                        name = "   ",
                        countryCode = "CM",
                        timeZone = "Africa/Douala",
                        speciesId = "clarias-gariepinus",
                        cycleStarted = false,
                        measuringBoxGrams = null,
                        tanks = listOf(TankDraft("Bac A", TankType.Tarp, TankShape.Known(4_000))),
                    ),
                )
            assertEquals(
                StartDestination.Today(farm.id),
                ResolveStart(active, base.tanks).destination.first { it is StartDestination.Today },
            )
            assertNull(checkNotNull(base.farms.farm(farm.id)).name)
            val sent =
                Json
                    .parseToJsonElement(
                        base.db
                            .outboxDao()
                            .forScope("farm:${farm.id.value}")
                            .first()
                            .payload,
                    ).jsonObject
            assertEquals(JsonNull, sent.getValue("name"))
            job.cancelAndJoin()

            val again = Job()
            val relaunchScope = CoroutineScope(coroutineContext + again)
            val relaunched = active(relaunchScope)
            assertNull(ReadFarmName(relaunched, base.farms)())
            again.cancelAndJoin()
        }

    @Test
    fun `un arret pendant l'accueil ne laisse pas de ferme orpheline, et le second accueil n'en cree qu'une`() =
        runTest {
            val job = Job()
            val scope = CoroutineScope(coroutineContext + job)
            val draft =
                FarmDraft(
                    name = "Audrey Aqua Fish",
                    countryCode = "CM",
                    timeZone = "Africa/Douala",
                    speciesId = "clarias-gariepinus",
                    cycleStarted = true,
                    measuringBoxGrams = 180,
                    tanks = listOf(TankDraft("Bac A", TankType.Tarp, TankShape.Known(4_000))),
                )

            // 1. Arrêt simulé entre l'écriture de la ferme et sa mise en ferme active : la ferme et le bac
            //    sont déjà écrits dans la transaction quand l'activation échoue.
            base.exec(
                "CREATE TRIGGER arret_simule BEFORE UPDATE OF activeFarmId ON installation " +
                    "BEGIN SELECT RAISE(ABORT, 'arrêt simulé'); END",
            )
            assertFails { CompleteWelcome(base.setup)(draft) }
            base.exec("DROP TRIGGER arret_simule")
            job.cancelAndJoin()

            // 2. Redémarrage : rien n'est resté, ni ferme, ni bac, ni outbox ; la porte rouvre l'accueil.
            val again = Job()
            val relaunchScope = CoroutineScope(coroutineContext + again)
            val relaunched = active(relaunchScope)
            assertEquals(listOf(0L, 0L, 0L), listOf(base.count("farm"), base.count("tank"), base.count("outbox")))
            assertEquals(
                StartDestination.Welcome,
                ResolveStart(relaunched, base.tanks).destination.first { it != StartDestination.Loading },
            )

            // 3. Le second accueil passe : une seule ferme, et c'est elle qui est active.
            val farm = CompleteWelcome(base.setup)(draft)
            assertEquals(listOf(farm.id), base.farms.farms().map { it.id })
            assertEquals(farm.id, relaunched.current())
            again.cancelAndJoin()

            // 4. Arrêt juste après l'accueil, sans rien d'autre : au redémarrage, la même ferme seule, active.
            val third = Job()
            val thirdScope = CoroutineScope(coroutineContext + third)
            val afterStop = active(thirdScope)
            assertEquals(
                StartDestination.Today(farm.id),
                ResolveStart(afterStop, base.tanks).destination.first {
                    it !=
                        StartDestination.Loading
                },
            )
            assertEquals(1L, base.count("farm"))
            third.cancelAndJoin()
        }

    /**
     * CA-01.5, l'autre moitié : une ferme active ne suffit pas, il lui faut un bac. Aucun chemin de M1
     * ne crée une ferme sans bac ; la création de ferme (US-100) en ouvrira un (voir jalons.md).
     */
    @Test
    fun `une ferme active sans bac rouvre l'accueil, et son premier bac ouvre Aujourd'hui`() =
        runTest {
            val job = Job()
            val scope = CoroutineScope(coroutineContext + job)
            val active = active(scope)
            val farm = base.farms.create("Ferme sans bac", "CM", "Africa/Douala")
            active.select(farm.id)
            assertEquals(farm.id, active.current())
            // La porte suit l'état publié, que Room met à jour sur sa propre coroutine : on l'attend, sinon
            // « aucune ferme » donnerait aussi l'accueil, pour une autre raison (course vue en CI Linux).
            active.state.first { it == ActiveFarmState.Selected(farm.id) }

            val start = ResolveStart(active, base.tanks)
            assertEquals(StartDestination.Welcome, start.destination.first { it != StartDestination.Loading })

            base.tanks.add(farm.id, TankDraft("Bac A", TankType.Tarp, TankShape.Known(4_000)))
            assertEquals(StartDestination.Today(farm.id), start.destination.first { it != StartDestination.Loading })
            job.cancelAndJoin()
        }
}
