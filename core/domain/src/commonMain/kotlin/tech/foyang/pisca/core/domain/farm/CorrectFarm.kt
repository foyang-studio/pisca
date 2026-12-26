package tech.foyang.pisca.core.domain.farm

import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.domain.welcome.FarmDraftRules
import tech.foyang.pisca.core.domain.welcome.InvalidWelcomeException
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem

/**
 * Corrige dans les paramètres ce que l'accueil a demandé (CA-01.1, ENF-8.4), avec les mêmes règles que lui.
 * Rien n'est écrit tant qu'un problème reste.
 */
public class CorrectFarm(
    private val activeFarm: ActiveFarm,
    private val correction: FarmCorrection,
) {
    public fun problems(draft: FarmDraft): List<WelcomeProblem> = FarmDraftRules.problems(draft)

    /**
     * @return les réponses telles qu'enregistrées ; un bac neuf y a son identifiant, et ne sera pas créé deux fois.
     * @throws InvalidWelcomeException si [problems] n'est pas vide.
     */
    public suspend operator fun invoke(draft: FarmDraft): FarmDraft {
        val problems = problems(draft)
        if (problems.isNotEmpty()) throw InvalidWelcomeException(problems)
        return correction.correct(checkNotNull(activeFarm.current()) { "Aucune ferme à corriger" }, draft)
    }
}
