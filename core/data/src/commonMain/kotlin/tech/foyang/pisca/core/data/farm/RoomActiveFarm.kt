package tech.foyang.pisca.core.data.farm

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.ActiveFarmState
import tech.foyang.pisca.core.model.FarmId

/**
 * La ferme active, enregistrée dans la base, ligne `installation` (ADR-015 §1). La base est la seule
 * source : l'accueil écrit la ferme et la ferme active dans la même transaction (Revue de la #20).
 *
 * Une valeur qui ne désigne plus une ferme existante (ferme purgée) se lit [ActiveFarmState.None] :
 * l'app revient alors au choix de ferme. Avant la première lecture, l'état est [ActiveFarmState.Loading].
 */
public class RoomActiveFarm(
    private val db: PiscaDatabase,
    private val writer: LocalWriter,
    scope: CoroutineScope,
) : ActiveFarm {
    override val state: StateFlow<ActiveFarmState> =
        db
            .activeFarmDao()
            .activeFarmId()
            .map { stored -> stored?.let { resolve(it) }?.let(ActiveFarmState::Selected) ?: ActiveFarmState.None }
            .stateIn(scope, SharingStarted.Eagerly, ActiveFarmState.Loading)

    override suspend fun current(): FarmId? =
        db
            .activeFarmDao()
            .activeFarmId()
            .first()
            ?.let { resolve(it) }

    /** @throws IllegalArgumentException si la ferme n'existe pas : la ferme n'est jamais implicite. */
    override suspend fun select(farmId: FarmId) {
        requireNotNull(db.farmDao().farm(farmId.value)) { "Ferme inconnue : ${farmId.value}" }
        writer.write { activateFarm(farmId) }
    }

    private suspend fun resolve(stored: String): FarmId? =
        runCatching { FarmId.of(stored) }.getOrNull()?.takeIf { db.farmDao().farm(it.value) != null }
}
