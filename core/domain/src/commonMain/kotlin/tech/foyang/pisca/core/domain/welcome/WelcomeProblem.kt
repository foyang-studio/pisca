package tech.foyang.pisca.core.domain.welcome

import tech.foyang.pisca.core.domain.tank.TankProblem

/** Ce qui empêche de terminer l'accueil. */
public sealed interface WelcomeProblem {
    /** Le nom dépasse [tech.foyang.pisca.core.domain.farm.FarmRules.MAX_NAME_LENGTH] caractères. */
    public data object FarmNameTooLong : WelcomeProblem

    public data object NoTank : WelcomeProblem

    public data object MeasuringBoxNotPositive : WelcomeProblem

    /** Le bac à l'indice [index] du brouillon a des [problems]. */
    public data class Tank(
        val index: Int,
        val problems: List<TankProblem>,
    ) : WelcomeProblem
}
