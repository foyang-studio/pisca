package tech.foyang.pisca.core.domain.tank

/** Un bac refusé, avec tout ce qu'il faut corriger. Rien n'est enregistré (CA-02.4). */
public class InvalidTankException(
    public val problems: List<TankProblem>,
) : IllegalArgumentException("Bac refusé : $problems")
