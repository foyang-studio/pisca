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
import tech.foyang.pisca.core.data.farm.DataStoreActiveFarm
import tech.foyang.pisca.core.domain.farm.ReadFarmName
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.InvalidWelcomeException
import tech.foyang.pisca.core.domain.welcome.ResolveStart
import tech.foyang.pisca.core.domain.welcome.StartDestination
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.FeedingMode
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/**
 * Le test de chaîne de M1 (tests.md §2.1) : base vide, fichier DataStore vide, aucune doublure. Les
 * vrais dépôts et les vrais cas d'usage, de l'accueil jusqu'à ce que lit l'écran suivant. Chaque
 * étape est vérifiée sur ce que lit l'étape d'après, jamais sur ce qu'elle vient d'écrire.
 */
class WelcomeChainTest {
    private val base = TestBase()
    private val directory = Files.createTempDirectory("chain").toFile()

    @AfterTest
    fun cleanUp() {
        directory.deleteRecursively()
    }

    @Test
    fun `de la base vide a l'ecran Aujourd'hui, puis apres une relance`() =
        runTest {
            val job = Job()
            val scope = CoroutineScope(coroutineContext + job)
            val active = DataStoreActiveFarm(DataStoreActiveFarm.store(directory.path, scope), base.farms, scope)
            val start = ResolveStart(active, base.tanks)
            val welcome = CompleteWelcome(base.setup, active)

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
            assertEquals(listOf("farm", "tank"), outbox.map { it.entityType })
            val sent = Json.parseToJsonElement(outbox.last().payload).jsonObject
            assertEquals(
                listOf("tarp", "rectangular", "200", "200", "100", "4000", "calculated"),
                listOf("type", "shape", "lengthCm", "widthCm", "waterDepthCm", "volumeLiters", "feedingMode").map {
                    sent.getValue(it).jsonPrimitive.content
                },
            )
            job.cancelAndJoin()

            // 6. Relance : nouveau DataStore sur le même fichier, la porte rouvre Aujourd'hui sans accueil.
            val again = Job()
            val relaunchScope = CoroutineScope(coroutineContext + again)
            val relaunched = DataStoreActiveFarm(DataStoreActiveFarm.store(directory.path, relaunchScope), base.farms, relaunchScope)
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
            val active = DataStoreActiveFarm(DataStoreActiveFarm.store(directory.path, scope), base.farms, scope)
            val farm =
                CompleteWelcome(base.setup, active)(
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
            val relaunched = DataStoreActiveFarm(DataStoreActiveFarm.store(directory.path, relaunchScope), base.farms, relaunchScope)
            assertNull(ReadFarmName(relaunched, base.farms)())
            again.cancelAndJoin()
        }
}
