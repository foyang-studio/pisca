package tech.foyang.pisca.core.designsystem.water

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalWindowInfo
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.motion.ambientMotion

/** Le temps de l'eau d'un écran. Un écran n'en fait avancer qu'un, partagé par ce qu'il anime. */
@Stable
public class WaterClock internal constructor(
    private val progress: State<Float>,
) {
    /** Le tour en cours, de 0 à 1. L'image à 1 est celle à 0 : l'eau s'arrête où elle est partie. À lire au dessin seulement. */
    internal val turn: Float get() = progress.value
}

/**
 * L'eau vit un tour (`ambientLoops` × `ambientLoopMs`), puis se fige pour ménager la batterie (mouvement.md M19). Elle repart au
 * retour sur l'écran ou dans l'app, et reste immobile si les animations sont réduites.
 *
 * @param running faux pour une eau qui attend : elle s'arrête où elle en est, et repart de là. Un écran à plusieurs vues n'en
 *   fait vivre qu'une.
 */
@Composable
public fun rememberWaterClock(running: Boolean = true): WaterClock {
    val turn = remember { Animatable(0f) }
    val alive = running && PiscaTheme.motion.decorative && LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(alive) {
        if (!alive) return@LaunchedEffect
        // Un tour interrompu reprend où il en était : les silures ne sautent pas.
        if (turn.value >= 1f) turn.snapTo(0f)
        turn.animateTo(1f, ambientMotion(1f - turn.value))
    }
    return remember(turn) { WaterClock(turn.asState()) }
}
