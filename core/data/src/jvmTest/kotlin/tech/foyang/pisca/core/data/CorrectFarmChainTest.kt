package tech.foyang.pisca.core.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tech.foyang.pisca.core.data.farm.RoomActiveFarm
import tech.foyang.pisca.core.domain.farm.CorrectFarm
import tech.foyang.pisca.core.domain.farm.ReadFarmDraft
import tech.foyang.pisca.core.domain.farm.ReadFarmName
import tech.foyang.pisca.core.domain.tank.InvalidTankException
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
 * Tout ce que l'accueil a demandé se corrige (ENF-8.4, CA-01.1). Base vide au départ, aucune doublure : l'accueil,
 * la correction, puis ce que lisent Aujourd'hui et une relance.
 */
class CorrectFarmChainTest {
    private val base = TestBase()

    private val answers =
        FarmDraft(
            name = "Ferme Mbouda",
            countryCode = "CM",
            timeZone = "Africa/Douala",
            speciesId = "clarias-gariepinus",
            cycleStarted = false,
            measuringBoxGrams = null,
            tanks =
                listOf(
                    TankDraft("Bac 1", TankType.Tarp, TankShape.Known(4_000)),
                    TankDraft("Bac 2", TankType.Pond, TankShape.Round(200, 100)),
                ),
        )

    private fun active(scope: CoroutineScope) = RoomActiveFarm(base.db, base.writer, scope)

    private suspend fun outbox(farmId: String) = base.db.outboxDao().forScope("farm:$farmId")

    @Test
    fun `de l'accueil a la correction, Aujourd'hui relit tout, puis apres une relance`() =
        runTest {
            val job = Job()
            val active = active(CoroutineScope(coroutineContext + job))
            val farm = CompleteWelcome(base.setup)(answers)
            val read = ReadFarmDraft(active, base.farms, base.tanks)
            val correct = CorrectFarm(active, base.correction)

            // 1. Le formulaire s'ouvre sur les réponses de l'accueil, chaque bac avec son identifiant.
            val before = checkNotNull(read())
            assertEquals(answers.tanks, before.tanks.map { it.copy(id = null) })
            assertEquals(base.tanks.tanks(farm.id).map { it.id }, before.tanks.map { it.id })
            val sent = outbox(farm.id.value).size

            // 2. Chaque réponse est corrigée : un bac change, un autre part, un troisième arrive.
            val corrected =
                before.copy(
                    name = " Audrey Aqua Fish ",
                    countryCode = "CI",
                    timeZone = "Africa/Abidjan",
                    speciesId = "hybride",
                    cycleStarted = true,
                    measuringBoxGrams = 180,
                    tanks =
                        listOf(
                            before.tanks[0].copy(
                                name = "Bac du puits",
                                shape = TankShape.Rectangular(400, 250, 100),
                                feedingMode = FeedingMode.Calculated,
                            ),
                            TankDraft("Bac neuf", TankType.Concrete, TankShape.Known(2_000)),
                        ),
                )
            correct(corrected)

            // 3. Ce qu'observe Aujourd'hui : la ferme et les bacs corrigés ; le bac corrigé garde sa place.
            val seen = base.farms.observe(farm.id).first()!!
            assertEquals("Audrey Aqua Fish", seen.name)
            assertEquals(
                listOf<Any?>("CI", "Africa/Abidjan", "hybride", true, 180),
                listOf(seen.countryCode, seen.timeZone, seen.speciesId, seen.cycleStarted, seen.measuringBoxGrams),
            )
            val tanks = base.tanks.observe(farm.id).first()
            assertEquals(listOf("Bac du puits" to 10_000L, "Bac neuf" to 2_000L), tanks.map { it.name to it.volumeLiters })
            assertEquals(before.tanks[0].id, tanks[0].id)
            assertEquals(FeedingMode.Calculated, tanks[0].feedingMode)

            // 4. Le serveur apprendra tout : la ferme, le bac corrigé, le bac retiré avec sa date, le bac neuf.
            val lines = outbox(farm.id.value).drop(sent)
            assertEquals(listOf("farm", "feeding_unit", "unit_weight_event", "tank", "tank", "tank"), lines.map { it.entityType })
            val payloads = lines.associate { it.entityId to Json.parseToJsonElement(it.payload).jsonObject }
            assertEquals("Audrey Aqua Fish", payloads.getValue(farm.id.value)["name"]!!.jsonPrimitive.content)
            assertNull(payloads.getValue(before.tanks[0].id!!.value)["deletedAt"])
            assertEquals(
                base.clock
                    .now()
                    .toEpochMilliseconds()
                    .toString(),
                payloads.getValue(before.tanks[1].id!!.value)["deletedAt"]!!.jsonPrimitive.content,
            )

            // 5. Une relance relit la même chose, et ouvre Aujourd'hui.
            job.cancelAndJoin()
            val secondJob = Job()
            val again = active(CoroutineScope(coroutineContext + secondJob))
            assertEquals(
                StartDestination.Today(farm.id),
                ResolveStart(again, base.tanks).destination.first { it != StartDestination.Loading },
            )
            assertEquals("Audrey Aqua Fish", ReadFarmName(again, base.farms)())
            assertEquals(tanks.map { it.id }, ReadFarmDraft(again, base.farms, base.tanks)()!!.tanks.map { it.id })
            secondJob.cancelAndJoin()
        }

    @Test
    fun `sans changement rien n'est ecrit, et une seule reponse changee n'ecrit qu'elle, avec l'unite qui la porte`() =
        runTest {
            val farm = CompleteWelcome(base.setup)(answers)
            val job = Job()
            val active = active(CoroutineScope(coroutineContext + job))
            val draft = ReadFarmDraft(active, base.farms, base.tanks)()!!
            val sent = outbox(farm.id.value).size

            CorrectFarm(active, base.correction)(draft)
            assertEquals(sent, outbox(farm.id.value).size)

            CorrectFarm(active, base.correction)(draft.copy(measuringBoxGrams = 200))
            assertEquals(listOf("farm", "feeding_unit", "unit_weight_event"), outbox(farm.id.value).drop(sent).map { it.entityType })
            job.cancelAndJoin()
        }

    @Test
    fun `une correction refusee ou interrompue ne laisse rien a moitie`() =
        runTest {
            val farm = CompleteWelcome(base.setup)(answers)
            val job = Job()
            val active = active(CoroutineScope(coroutineContext + job))
            val draft = ReadFarmDraft(active, base.farms, base.tanks)()!!
            val sent = outbox(farm.id.value)
            val correct = CorrectFarm(active, base.correction)

            val refused = assertFailsWith<InvalidWelcomeException> { correct(draft.copy(name = "x".repeat(61), tanks = emptyList())) }
            assertEquals(listOf(WelcomeProblem.FarmNameTooLong, WelcomeProblem.NoTank), refused.problems)

            // La panne arrive après l'écriture de la ferme, sur le bac : la ferme aussi revient en arrière.
            base.exec("CREATE TRIGGER panne BEFORE UPDATE ON tank BEGIN SELECT RAISE(ABORT, 'panne'); END")
            assertFails { correct(draft.copy(name = "Autre nom", tanks = draft.tanks.map { it.copy(name = it.name + " bis") })) }
            assertEquals("Ferme Mbouda", base.farms.farm(farm.id)!!.name)
            assertEquals(sent, outbox(farm.id.value))
            job.cancelAndJoin()
        }

    @Test
    fun `le bac d'une autre ferme ne se corrige pas d'ici`() =
        runTest {
            val other = base.farms.create("Autre", "CM", "Africa/Douala")
            val foreign = base.tanks.add(other.id, TankDraft("Bac B", TankType.Tarp, TankShape.Known(1_000)))
            val farm = CompleteWelcome(base.setup)(answers)
            assertFails { base.correction.correct(farm.id, answers.copy(tanks = listOf(answers.tanks[0].copy(id = foreign.id)))) }
            assertEquals(listOf(foreign), base.tanks.tanks(other.id))
        }

    @Test
    fun `l'enregistrement rend les reponses telles que la base les relit, bac neuf compris`() =
        runTest {
            val farm = CompleteWelcome(base.setup)(answers)
            val job = Job()
            val active = active(CoroutineScope(coroutineContext + job))
            val read = ReadFarmDraft(active, base.farms, base.tanks)
            val before = read()!!
            val given =
                before.copy(
                    name = " Audrey ",
                    tanks = listOf(before.tanks[1], TankDraft(" Bac neuf ", TankType.Concrete, TankShape.Known(2_000))),
                )
            val stored = CorrectFarm(active, base.correction)(given)
            assertEquals(read(), stored)

            // Enregistrer de nouveau ce qui a été rendu n'écrit rien : le bac neuf n'est pas recréé.
            val sent = outbox(farm.id.value).size
            CorrectFarm(active, base.correction)(stored)
            assertEquals(sent, outbox(farm.id.value).size)
            job.cancelAndJoin()
        }

    @Test
    fun `sans le cas d'usage, le depot refuse aussi un nom trop long et un bac impossible`() =
        runTest {
            val farm = CompleteWelcome(base.setup)(answers)
            val tanks = base.tanks.tanks(farm.id).map { TankDraft(it.name, it.type, it.shape, it.feedingMode, it.id) }
            assertFailsWith<IllegalArgumentException> {
                base.correction.correct(
                    farm.id,
                    answers.copy(name = "x".repeat(61), tanks = tanks),
                )
            }
            assertFailsWith<InvalidTankException> {
                base.correction.correct(farm.id, answers.copy(name = "Autre", tanks = tanks.map { it.copy(shape = TankShape.Known(0)) }))
            }
            assertEquals("Ferme Mbouda", base.farms.farm(farm.id)!!.name)
        }
}
