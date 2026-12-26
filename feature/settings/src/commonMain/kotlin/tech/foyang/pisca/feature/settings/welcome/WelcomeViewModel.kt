package tech.foyang.pisca.feature.settings.welcome

import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.model.FarmId

/** L'accueil de configuration (E1) : le formulaire vide, avec ses réponses par défaut, qui crée la ferme. */
public class WelcomeViewModel(
    catalog: WelcomeCatalog,
    completeWelcome: CompleteWelcome,
    onSaveFailure: (Throwable) -> Unit = {},
) : FarmFormViewModel(catalog, WelcomeSource(completeWelcome), onSaveFailure)

private class WelcomeSource(
    private val completeWelcome: CompleteWelcome,
) : FarmFormSource {
    override val correcting = false

    override suspend fun read(): FarmDraft? = null

    override fun problems(draft: FarmDraft) = completeWelcome.problems(draft)

    override suspend fun save(draft: FarmDraft): FarmId = completeWelcome(draft).id
}
