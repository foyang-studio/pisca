package tech.foyang.pisca.core.platform

import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Les horloges du système, lues ici et nulle part ailleurs (R7). L'assemblage de l'app les lie une
 * fois : `FarmClock` pour dater les écritures, [processUptimeMillis] pour l'écran d'ouverture. Les
 * tests passent leurs propres horloges.
 */
public object SystemClocks {
    /** L'instant présent, pour dater ce qui s'écrit. */
    public fun now(): Instant = Clock.System.now()

    /**
     * Les millisecondes écoulées depuis le lancement du processus. Sur Android, `t = 0` est l'instant où
     * le système a lancé le processus, avant même le splash système : l'ouverture se lit donc sur le
     * temps réel de l'utilisatrice, et un appareil lent la voit comprimée (ADR-004).
     */
    public fun processUptimeMillis(): Long = platformUptimeMillis()
}

internal expect fun platformUptimeMillis(): Long
