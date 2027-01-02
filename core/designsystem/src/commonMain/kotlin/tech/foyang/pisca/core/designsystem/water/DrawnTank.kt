package tech.foyang.pisca.core.designsystem.water

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.TankTwin

/**
 * Le bac dessiné (composants.md §14, ADR-016) : sa forme et ses proportions viennent des dimensions saisies, son bord dit sa matière.
 *
 * Le dessin ne ment pas : une forme inconnue reçoit un dessin neutre, en pointillés ; le bord au-dessus de l'eau est le même pour
 * tous, car la hauteur du bac n'est pas connue ; deux silures disent qu'il est habité, jamais combien ils sont. TalkBack ignore
 * le dessin : les mots et les chiffres sont à côté.
 *
 * @param stocked vrai si un lot est en cours. Sinon l'eau est seule, et des bulles la font vivre. Un lot qui arrive fait
 *   apparaître ses silures en fondu, ou d'un coup si les animations sont réduites.
 * @param onWater le bac est posé sur l'en-tête d'eau : ses couleurs s'éclaircissent.
 * @param clock le temps de l'eau, partagé par les dessins d'un même écran.
 */
@Composable
public fun DrawnTank(
    outline: TankOutline,
    material: TankMaterial,
    modifier: Modifier = Modifier,
    stocked: Boolean = true,
    onWater: Boolean = false,
    clock: WaterClock = rememberWaterClock(),
) {
    val colors = if (onWater) PiscaTheme.scenery.tankOnWater else PiscaTheme.scenery.tank
    val silure = remember { SideSilure() }
    val motion = PiscaTheme.motion
    val life = animateFloatAsState(if (stocked) 1f else 0f, if (motion.reduced) snap() else motion.slowEffects())
    Spacer(
        modifier
            .aspectRatio(TankTwin.ASPECT)
            .drawWithCache {
                val drawing = TankDrawing(outline, material, colors, silure, size, this)
                onDrawBehind { with(drawing) { draw(clock.turn, life.value) } }
            },
    )
}
