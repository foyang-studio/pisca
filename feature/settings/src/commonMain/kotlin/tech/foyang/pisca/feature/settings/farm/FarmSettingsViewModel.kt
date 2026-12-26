package tech.foyang.pisca.feature.settings.farm

import tech.foyang.pisca.core.domain.farm.CorrectFarm
import tech.foyang.pisca.core.domain.farm.ReadFarmDraft
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.feature.settings.welcome.FarmFormSource
import tech.foyang.pisca.feature.settings.welcome.FarmFormViewModel

/** La rubrique Ferme : le même formulaire que l'accueil, ouvert sur les réponses enregistrées (ENF-8.4). */
public class FarmSettingsViewModel(
    catalog: WelcomeCatalog,
    readFarm: ReadFarmDraft,
    correctFarm: CorrectFarm,
    onSaveFailure: (Throwable) -> Unit = {},
) : FarmFormViewModel(catalog, CorrectionSource(readFarm, correctFarm), onSaveFailure)

private class CorrectionSource(
    private val readFarm: ReadFarmDraft,
    private val correctFarm: CorrectFarm,
) : FarmFormSource {
    override val correcting = true

    override suspend fun read(): FarmDraft? = readFarm()

    override fun problems(draft: FarmDraft) = correctFarm.problems(draft)

    override suspend fun save(draft: FarmDraft): FarmId? {
        correctFarm(draft)
        return null
    }
}
