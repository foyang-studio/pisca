package tech.foyang.pisca.feature.settings.welcome

import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.FarmId

/** Ce que le formulaire de la ferme lit et enregistre : l'accueil crée une ferme, les paramètres la corrigent. */
internal interface FarmFormSource {
    /** Vrai pour une correction : le formulaire s'ouvre sur [read], et changer de pays se confirme. */
    val correcting: Boolean

    /** Les réponses enregistrées ; `null` s'il n'y a pas encore de ferme. */
    suspend fun read(): FarmDraft?

    fun problems(draft: FarmDraft): List<WelcomeProblem>

    /** @return la ferme créée ; `null` pour une correction. */
    suspend fun save(draft: FarmDraft): FarmId?
}
