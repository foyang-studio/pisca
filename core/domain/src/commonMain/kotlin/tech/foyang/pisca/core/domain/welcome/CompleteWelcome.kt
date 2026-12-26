package tech.foyang.pisca.core.domain.welcome

import tech.foyang.pisca.core.model.Farm

/**
 * Termine l'accueil (US-01) : vérifie les réponses, puis [FarmSetup] enregistre la ferme, ses bacs et
 * la ferme active en une seule écriture. Rien n'est écrit tant qu'un problème reste.
 */
public class CompleteWelcome(
    private val setup: FarmSetup,
) {
    public fun problems(draft: FarmDraft): List<WelcomeProblem> = FarmDraftRules.problems(draft)

    /** @throws InvalidWelcomeException si [problems] n'est pas vide. */
    public suspend operator fun invoke(draft: FarmDraft): Farm {
        val problems = problems(draft)
        if (problems.isNotEmpty()) throw InvalidWelcomeException(problems)
        return setup.complete(draft)
    }
}
