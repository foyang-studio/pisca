package tech.foyang.pisca.core.domain.farm

import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.FarmId

/**
 * L'enregistrement d'une ferme corrigée : la ferme et ses bacs, en une seule transaction, chacun avec sa
 * ligne d'outbox. Ce qui n'a pas changé n'est pas réécrit. Un bac absent du brouillon est retiré.
 */
public fun interface FarmCorrection {
    public suspend fun correct(
        farmId: FarmId,
        draft: FarmDraft,
    )
}
