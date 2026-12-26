package tech.foyang.pisca.core.domain.welcome

import tech.foyang.pisca.core.domain.farm.FarmRules
import tech.foyang.pisca.core.domain.tank.TankRules

/** Ce qui empêche d'enregistrer une ferme : les mêmes règles à l'accueil (US-01) et dans les paramètres (ENF-8.4). */
public object FarmDraftRules {
    public fun problems(draft: FarmDraft): List<WelcomeProblem> =
        buildList {
            if (!FarmRules.nameFits(draft.name)) add(WelcomeProblem.FarmNameTooLong)
            if (draft.tanks.isEmpty()) add(WelcomeProblem.NoTank)
            if (draft.measuringBoxGrams != null && draft.measuringBoxGrams <= 0) add(WelcomeProblem.MeasuringBoxNotPositive)
            draft.tanks.forEachIndexed { index, tank ->
                TankRules.problems(tank.name, tank.shape).takeIf { it.isNotEmpty() }?.let { add(WelcomeProblem.Tank(index, it)) }
            }
        }
}
