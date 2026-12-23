package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankKind
import tech.foyang.pisca.core.model.TankShape

/** Les bacs d'une ferme. Chaque écriture ajoute sa ligne d'outbox dans la même transaction. */
public interface TankRepository {
    /** @throws InvalidTankException si [TankRules.problems] n'est pas vide. */
    public suspend fun add(
        farmId: FarmId,
        name: String,
        kind: TankKind,
        shape: TankShape,
    ): Tank

    /** Les bacs de la ferme, dans l'ordre de leur création. */
    public suspend fun tanks(farmId: FarmId): List<Tank>
}
