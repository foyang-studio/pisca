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

    suspend fun save(draft: FarmDraft): Saved

    /**
     * Ce que l'enregistrement a fait.
     *
     * @property created la ferme créée par l'accueil ; `null` pour une correction.
     * @property stored les réponses corrigées, telles qu'enregistrées ; `null` à l'accueil, qui se ferme.
     */
    data class Saved(
        val created: FarmId? = null,
        val stored: FarmDraft? = null,
    )
}
