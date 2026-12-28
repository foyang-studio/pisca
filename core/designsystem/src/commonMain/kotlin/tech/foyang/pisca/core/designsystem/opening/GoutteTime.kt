package tech.foyang.pisca.core.designsystem.opening

/**
 * L'instant d'une image de l'ouverture.
 *
 * @property nowMillis l'horloge du processus : elle anime ce qui vit (caustiques, bulles).
 * @property playedMillis le temps écoulé depuis le relais : il fait nager les silures.
 * @property holdMillis la durée de l'attente des données, si l'app attend : elle allume le sonar.
 */
internal class GoutteTime(
    val nowMillis: Long,
    val playedMillis: Long,
    val holdMillis: Long?,
)
