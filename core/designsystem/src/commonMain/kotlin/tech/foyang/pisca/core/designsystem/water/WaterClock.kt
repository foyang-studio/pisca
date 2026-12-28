package tech.foyang.pisca.core.designsystem.water

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalWindowInfo
import tech.foyang.pisca.core.designsystem.PiscaTheme

/** Le temps de l'eau d'un écran. Un écran n'en a qu'un, partagé par son en-tête et ses bacs. */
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
 */
@Composable
public fun rememberWaterClock(): WaterClock {
    val turn = remember { Animatable(0f) }
    val motion = PiscaTheme.motion
    val alive = motion.decorative && LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(alive) {
        if (!alive) return@LaunchedEffect
        // Un tour interrompu reprend où il en était : les silures ne sautent pas.
        if (turn.value >= 1f) turn.snapTo(0f)
        turn.animateTo(1f, motion.ambient(1f - turn.value))
    }
    return remember(turn) { WaterClock(turn.asState()) }
}
