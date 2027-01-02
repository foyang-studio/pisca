package tech.foyang.pisca.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import tech.foyang.pisca.core.designsystem.motion.PiscaWaits
import tech.foyang.pisca.core.domain.engine.meal.Appetite
import tech.foyang.pisca.core.domain.engine.meal.FeedQuantity
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusal
import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.domain.today.MealGestures
import tech.foyang.pisca.core.domain.today.MealMoment
import tech.foyang.pisca.core.domain.today.ReadFarmDay
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import kotlin.time.Instant

/** La ferme active, sa journée et ses bacs, relus dès qu'une correction les change (ENF-8.4), à chaque retour et à chaque geste. */
@OptIn(ExperimentalCoroutinesApi::class)
public class TodayViewModel(
    activeFarm: ActiveFarm,
    farms: FarmRepository,
    tanks: TankRepository,
    private val readDay: ReadFarmDay,
    private val gestures: MealGestures,
    /** Reçoit la panne d'une lecture ou d'un enregistrement raté, pour le journal de plantage local (ENF-7). */
    private val onFailure: (Throwable) -> Unit = {},
) : ViewModel(),
    DayActions {
    private val returns = MutableStateFlow(0)
    private val entry = MutableStateFlow(DayEntry())

    private val read: Flow<TodayUiState> =
        activeFarm.state.flatMapLatest { active ->
            if (active is ActiveFarmState.Selected) {
                combine(
                    farms.observe(active.farmId),
                    tanks.observe(active.farmId),
                    returns,
                ) { farm, all, _ -> read(active.farmId, farm, all) }
            } else {
                flowOf(TodayUiState())
            }
        }

    public val state: StateFlow<TodayUiState> =
        combine(read, entry) { state, entry -> state.copy(entry = entry) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, TodayUiState())

    private suspend fun read(
        farmId: FarmId,
        farm: Farm?,
        tanks: List<Tank>,
    ): TodayUiState {
        var state = TodayUiState(loaded = true, farmName = farm?.name, tanks = tanks, unreadable = true)
        attempt({}) {
            val day = readDay(farmId)
            state = state.copy(unreadable = false, stocked = day?.stockedTanks.orEmpty(), day = day)
        }
        return state
    }

    /** L'écran revient, ou une minute a passé : un lot a pu être mis dans un bac, un repas a pu arriver. */
    override fun refresh() {
        returns.update { it + 1 }
    }

    override fun open(key: MealKey?) {
        entry.update { it.copy(opened = key) }
    }

    override fun adjust(
        key: MealKey,
        up: Boolean,
    ) {
        val day = state.value.day ?: return
        val line = day.line(key) ?: return
        entry.update { it.copy(adjusted = it.adjusted + (key to day.stepped(line.tank, it.quantity(day, line), up))) }
    }

    override fun feed(
        key: MealKey,
        quantity: FeedQuantity?,
        at: LocalTime?,
    ) {
        val day = state.value.day ?: return
        val line = day.line(key)?.takeIf { it.meal.fed == null && key !in entry.value.saving } ?: return
        val given = quantity ?: entry.value.quantity(day, line)
        if (given == null || given.isZero) open(key) else record(day, line, given, at, typed = quantity)
    }

    private fun record(
        day: FarmDay,
        line: MealLine,
        given: FeedQuantity,
        at: LocalTime?,
        typed: FeedQuantity?,
    ) {
        val key = line.key
        val failed = { notice: DayNotice? ->
            // Ce que l'éleveur vient de taper reste sur le bouton : il n'a pas à le redire.
            val kept: Map<MealKey, FeedQuantity> = if (notice == null || typed == null) emptyMap() else mapOf(key to typed)
            entry.update { it.copy(saving = it.saving - key, notice = notice, adjusted = it.adjusted + kept) }
        }
        entry.update { it.copy(saving = it.saving + key, opened = null, notice = null) }
        viewModelScope.launch {
            attempt(failed) {
                val time =
                    at ?: line.meal.planned.time
                        .takeIf { line.moment == MealMoment.Unrecorded }
                val event = gestures.feed(line.tank.plan, line.meal, given, at = time?.let(day::instantOf))
                // « saving » reste : le bouton ne revient pas entre l'écriture et sa relecture.
                entry.update { it.copy(adjusted = it.adjusted - key) }
                announce(DayNotice.Fed(key, line.tank.tank.name, given, line.tank.plan.batch, event))
            }
            refresh()
        }
    }

    override fun note(
        key: MealKey,
        appetite: Appetite,
    ) {
        val line = state.value.day?.line(key) ?: return
        viewModelScope.launch {
            attempt({ notice -> entry.update { it.copy(notice = notice) } }) { gestures.note(line.tank.plan, line.meal, appetite) }
            refresh()
        }
    }

    override fun undo(key: MealKey) {
        val line = state.value.day?.line(key) ?: return
        val announced = (entry.value.notice as? DayNotice.Fed)?.takeIf { it.key == key }
        val event = announced?.event ?: line.meal.fed ?: return
        entry.update { it.copy(notice = null, opened = null) }
        viewModelScope.launch {
            attempt({ notice -> entry.update { it.copy(notice = notice) } }) {
                gestures.undo(line.tank.plan.batch, event)
                entry.update { it.copy(saving = it.saving - key) }
            }
            refresh()
        }
    }

    /** [notice] reste dix secondes (CA-21.3), ou jusqu'au suivant. */
    private fun announce(notice: DayNotice) {
        entry.update { it.copy(notice = notice) }
        viewModelScope.launch {
            delay(PiscaWaits.UNDO)
            entry.update { if (it.notice === notice) it.copy(notice = null) else it }
        }
    }

    /**
     * Un refus attendu, comme un repas déjà marqué ailleurs, se lit sur la journée relue : rien à annoncer, sauf une heure à
     * venir, que l'éleveur doit changer. Toute autre panne va au journal ; ses types vivent dans `core:data`, que ce module ne voit pas.
     */
    @Suppress("TooGenericExceptionCaught")
    private suspend fun attempt(
        failed: (DayNotice?) -> Unit,
        block: suspend () -> Unit,
    ) {
        try {
            block()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (refused: HusbandryRefusedException) {
            failed(DayNotice.InFuture.takeIf { refused.refusal == HusbandryRefusal.InTheFuture })
        } catch (failure: Exception) {
            onFailure(failure)
            failed(DayNotice.Failed)
        }
    }
}

/** L'instant de [time], aujourd'hui à l'heure de la ferme. */
private fun FarmDay.instantOf(time: LocalTime): Instant = LocalDateTime(readAt.date, time).toInstant(TimeZone.of(farm.timeZone))
