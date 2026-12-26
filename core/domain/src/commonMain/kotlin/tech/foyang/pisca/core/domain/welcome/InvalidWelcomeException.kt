package tech.foyang.pisca.core.domain.welcome

/** Un accueil refusé, avec tout ce qu'il faut corriger. */
public class InvalidWelcomeException(
    public val problems: List<WelcomeProblem>,
) : IllegalArgumentException("Accueil refusé : $problems")
