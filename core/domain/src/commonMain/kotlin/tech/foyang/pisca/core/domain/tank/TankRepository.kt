package tech.foyang.pisca.core.domain.tank

import kotlinx.coroutines.flow.Flow
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank

/** Les bacs d'une ferme. Chaque écriture ajoute sa ligne d'outbox dans la même transaction. */
public interface TankRepository {
    /** @throws InvalidTankException si [TankRules.problems] n'est pas vide ; rien n'est alors écrit. */
    public suspend fun add(
        farmId: FarmId,
        tank: TankDraft,
    ): Tank

    /** Les bacs en service de la ferme, dans l'ordre de leur création. Les archivés se lisent dans [TankArchive]. */
    public suspend fun tanks(farmId: FarmId): List<Tank>

    /** Les mêmes, relus à chaque bac ajouté, corrigé, retiré ou archivé. */
    public fun observe(farmId: FarmId): Flow<List<Tank>>
}
