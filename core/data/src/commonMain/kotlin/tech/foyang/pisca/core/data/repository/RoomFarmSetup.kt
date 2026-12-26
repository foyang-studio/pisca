package tech.foyang.pisca.core.data.repository

import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.domain.farm.FarmRules
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.FarmSetup
import tech.foyang.pisca.core.model.Farm
import tech.foyang.pisca.core.model.FarmId

/**
 * L'accueil enregistré en une transaction : la ferme, ses bacs, puis la ferme active, tout ou rien
 * (CA-01.5). Un arrêt pendant l'accueil ne laisse donc ni ferme orpheline, ni ferme active sans bac.
 */
public class RoomFarmSetup(
    private val writer: LocalWriter,
) : FarmSetup {
    override suspend fun complete(draft: FarmDraft): Farm {
        require(draft.tanks.isNotEmpty()) { "Un accueil sans bac (CA-01.5)" }
        return writer.write {
            val farm =
                insertFarm(
                    Farm(
                        id = FarmId.new(),
                        name = FarmRules.name(draft.name),
                        countryCode = draft.countryCode,
                        timeZone = draft.timeZone,
                        speciesId = draft.speciesId,
                        cycleStarted = draft.cycleStarted,
                        measuringBoxGrams = draft.measuringBoxGrams,
                    ),
                )
            farm.measuringBoxGrams?.let { weighMeasuringBox(farm.id, it) }
            draft.tanks.forEach { insertTank(farm.id, it) }
            activateFarm(farm.id)
            farm
        }
    }
}
