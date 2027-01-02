package tech.foyang.pisca.feature.today

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import tech.foyang.pisca.core.domain.engine.meal.FedMeal
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.engine.meal.MealSlot
import tech.foyang.pisca.core.domain.engine.meal.UnitWeight
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.husbandry.Batch
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.BatchRepository
import tech.foyang.pisca.core.domain.husbandry.EntryKind
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.domain.husbandry.FeedingUnits
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.HusbandryEvent
import tech.foyang.pisca.core.domain.husbandry.HusbandryJournal
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException
import tech.foyang.pisca.core.domain.husbandry.MarkFed
import tech.foyang.pisca.core.domain.husbandry.NoteAppetite
import tech.foyang.pisca.core.domain.husbandry.UndoFed
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.domain.tank.TankFeedingSettings
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.domain.today.MealGestures
import tech.foyang.pisca.core.domain.today.ReadFarmDay
import tech.foyang.pisca.core.domain.today.ReadTankDay
import tech.foyang.pisca.core.model.BatchId
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.RecordSource
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode
import tech.foyang.pisca.core.packs.EmbeddedFarmPacks
import tech.foyang.pisca.core.testing.FixedClock
import java.lang.reflect.Proxy
import kotlin.time.Instant

/**
 * Une ferme à Douala, sa journée lue par le vrai pack et les vrais calculs ; seul le stockage est en mémoire. Le premier bac a
 * un lot de 300 depuis cent jours, mesuré à la boîte de 180 g ; le second attend le sien.
 */
internal class RealFarm(
    private val weighedBox: Boolean = true,
    private val stockedCount: Long? = 300,
    mode: FeedingMode = FeedingMode.Satiety,
) {
    val farm = Farm(FarmId.new(), "Ferme Mbouda", "CM", "Africa/Douala")
    val tanks =
        listOf(
            Tank(TankId.new(), farm.id, "Bac 1", TankType.Tarp, TankShape.Rectangular(400, 250, 100), 10_000, mode),
            Tank(TankId.new(), farm.id, "Étang du bas", TankType.Pond, TankShape.Known(85_500), 85_500, FeedingMode.Satiety),
        )
    val batch =
        Batch(BatchId.new(), farm.id, BatchDraft(tanks.first().id, LocalDate(2026, 9, 21), stockedCount), speciesId = "clarias-gariepinus")
    val box = FeedingUnit(PiscaId.new(), name = null, measuringBox = true)
    val events = mutableListOf<HusbandryEvent>()
    var choices = FeedingChoices()
    val clock = FixedClock()

    /** La prochaine lecture ou écriture échoue ainsi. */
    var readFailure: Exception? = null
    var writeFailure: Exception? = null

    /** Retient les écritures tant qu'elle n'est pas ouverte. */
    var gate: CompletableDeferred<Unit>? = null

    private val journal =
        object : HusbandryJournal {
            override suspend fun record(
                farmId: FarmId,
                batchId: BatchId,
                entry: HusbandryEntry,
                at: Instant?,
                source: RecordSource,
            ): HusbandryEvent {
                gate?.await()
                writeFailure?.let { throw it }
                val instant = at ?: clock.now()
                if (instant > clock.now()) throw HusbandryRefusedException(HusbandryRefusal.InTheFuture)
                return HusbandryEvent(PiscaId.new(), entry, instant, instant.toLocalDateTime(DOUALA).date, source, reversed = false)
                    .also(events::add)
            }

            override suspend fun reverse(
                farmId: FarmId,
                batchId: BatchId,
                event: HusbandryEvent,
            ) {
                val at = events.indexOfFirst { it.id == event.id && !it.reversed }
                if (at < 0) throw HusbandryRefusedException(HusbandryRefusal.UnknownEvent)
                events[at] = events[at].copy(reversed = true)
            }

            override suspend fun events(
                farmId: FarmId,
                batchId: BatchId,
                kinds: Set<EntryKind>,
            ): List<HusbandryEvent> = events.toList()
        }

    private val settings =
        answering<TankFeedingSettings> { choices }
    private val units =
        answering<FeedingUnits> { method ->
            val weight = UnitWeight(box.id.value, 180, LocalDateTime(DAY, LocalTime(0, 0)), appliesToPast = true)
            if (method.startsWith("units")) listOf(box) else listOfNotNull(weight.takeIf { weighedBox })
        }
    val farms = answering<FarmRepository> { method -> if (method.startsWith("observe")) MutableStateFlow(farm) as Flow<Farm?> else farm }
    val tankStore =
        answering<TankRepository> { method ->
            readFailure?.takeIf { !method.startsWith("observe") }?.let { throw it }
            if (method.startsWith("observe")) MutableStateFlow(tanks) else tanks
        }
    val active =
        object : ActiveFarm {
            override val state = MutableStateFlow(ActiveFarmState.Selected(farm.id))

            override suspend fun current() = farm.id

            override suspend fun select(farmId: FarmId) = Unit
        }
    val read =
        ReadFarmDay(
            farms,
            tankStore,
            answering<BatchRepository> {
                listOf(batch)
            },
            units,
            ReadTankDay(journal, settings, EmbeddedFarmPacks()),
            clock,
        )
    val gestures = MealGestures(MarkFed(journal), NoteAppetite(journal), UndoFed(journal))

    fun at(
        hour: Int,
        minute: Int = 0,
    ) = apply { clock.set(LocalDateTime(DAY, LocalTime(hour, minute)).toInstant(DOUALA)) }

    /** Les quatre repas de la veille, de [halves] demi-boîtes chacun. */
    fun fedYesterday(halves: Long = 11) =
        apply {
            listOf(7, 11, 15, 19).forEachIndexed { index, hour ->
                val time = LocalDateTime(YESTERDAY, LocalTime(hour, 0))
                val meal =
                    FedMeal(YESTERDAY, time.time, MealSlot(index + 1, 4), FeedQuantity.Units(halves, box.id.value), FeedingMode.Satiety)
                events +=
                    HusbandryEvent(PiscaId.new(), HusbandryEntry.Meal(meal), time.toInstant(DOUALA), YESTERDAY, RecordSource.Entry, false)
            }
        }

    fun day(): FarmDay = checkNotNull(runBlocking { read(farm.id) })

    /** La clé du [rank]-ième repas du premier bac. */
    fun key(rank: Int) = MealKey(tanks.first().id, DAY, rank)

    companion object {
        val DAY = LocalDate(2026, 12, 30)
        val YESTERDAY = LocalDate(2026, 12, 29)
        val DOUALA = TimeZone.of("Africa/Douala")

        /** Un dépôt dont chaque méthode, suspendue ou non, répond selon son nom. */
        private inline fun <reified T> answering(crossinline answer: (String) -> Any?): T =
            Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, _ -> answer(method.name) } as T
    }
}
