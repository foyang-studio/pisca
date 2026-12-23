package tech.foyang.pisca.core.ui.opening

/**
 * L'horloge de l'écran d'ouverture (ADR-004) : les millisecondes écoulées depuis le lancement du processus.
 * Sur Android, `t = 0` est l'instant où le système a lancé le processus, avant même le splash système :
 * l'animation se lit donc sur le temps réel de l'utilisatrice, et un appareil lent la voit comprimée.
 */
internal expect fun processUptimeMillis(): Long
