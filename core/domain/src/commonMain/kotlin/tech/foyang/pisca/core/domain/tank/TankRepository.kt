package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank

/** Les bacs d'une ferme. Chaque écriture ajoute sa ligne d'outbox dans la même transaction. */
public interface TankRepository {
    /** @throws InvalidTankException si [TankRules.problems] n'est pas vide ; rien n'est alors écrit. */
    public suspend fun add(
        farmId: FarmId,
        tank: TankDraft,
    ): Tank

    /** Les bacs de la ferme, dans l'ordre de leur création. */
    public suspend fun tanks(farmId: FarmId): List<Tank>
}
