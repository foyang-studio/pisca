package tech.foyang.pisca.core.domain.welcome

import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.FarmRules
import tech.foyang.pisca.core.domain.tank.TankRules
import tech.foyang.pisca.core.model.Farm

/**
 * Termine l'accueil (US-01) : vérifie les réponses, enregistre la ferme et ses bacs, puis la rend
 * active. Rien n'est écrit tant qu'un problème reste.
 */
public class CompleteWelcome(
    private val setup: FarmSetup,
    private val activeFarm: ActiveFarm,
) {
    public fun problems(draft: FarmDraft): List<WelcomeProblem> =
        buildList {
            if (!FarmRules.nameFits(draft.name)) add(WelcomeProblem.FarmNameTooLong)
            if (draft.tanks.isEmpty()) add(WelcomeProblem.NoTank)
            if (draft.measuringBoxGrams != null && draft.measuringBoxGrams <= 0) add(WelcomeProblem.MeasuringBoxNotPositive)
            draft.tanks.forEachIndexed { index, tank ->
                TankRules.problems(tank.name, tank.shape).takeIf { it.isNotEmpty() }?.let { add(WelcomeProblem.Tank(index, it)) }
            }
        }

    /** @throws InvalidWelcomeException si [problems] n'est pas vide. */
    public suspend operator fun invoke(draft: FarmDraft): Farm {
        val problems = problems(draft)
        if (problems.isNotEmpty()) throw InvalidWelcomeException(problems)
        return setup.complete(draft).also { activeFarm.select(it.id) }
    }
}
