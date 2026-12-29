package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.domain.husbandry.HusbandryRefusedException
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId

/**
 * Les bacs qui ne servent plus mais dont l'histoire reste (ADR-006 §1). Un bac archivé sort de [TankRepository] ; ses lots
 * restent consultables, et il n'en reçoit pas de nouveau.
 */
public interface TankArchive {
    /** Les bacs archivés de la ferme, dans l'ordre de leur création. */
    public suspend fun archived(farmId: FarmId): List<Tank>

    /**
     * Archive un bac ; sans effet s'il l'est déjà.
     *
     * @throws HusbandryRefusedException si un lot y est ouvert, ou si c'est le dernier bac en service : une ferme sans bac
     *   rouvrirait l'accueil (CA-01.5).
     */
    public suspend fun archive(
        farmId: FarmId,
        tankId: TankId,
    )

    /** Remet un bac en service ; sans effet s'il l'est déjà. */
    public suspend fun restore(
        farmId: FarmId,
        tankId: TankId,
    )
}
