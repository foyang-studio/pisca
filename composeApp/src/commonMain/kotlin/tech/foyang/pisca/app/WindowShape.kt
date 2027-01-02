package tech.foyang.pisca.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.roundToIntRect
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.TankPanes as Tokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.ui.screen.WindowFold

/**
 * Ce que la fenêtre permet (ADR-017).
 *
 * @property size la fenêtre entière, et non la place qui reste au-dessus du clavier : la barre changerait de côté pendant une
 *   saisie.
 * @property fold la pliure d'un appareil à moitié ouvert, ou sa charnière ; un pli à plat n'en est pas une.
 */
@Immutable
internal data class WindowShape(
    val size: DpSize,
    val fold: WindowFold? = null,
) {
    /** La barre va à gauche si la fenêtre est large, ou basse sans être étroite : 360 x 400 dp la garde en bas. */
    val barAtSide: Boolean
        get() =
            size.width >= PiscaLayout.sideBarFrom ||
                (size.height < PiscaLayout.sideBarBelowHeight && size.width >= PiscaLayout.sideBarMinWidth)

    /** La liste des bacs et une fiche tiennent côte à côte, ou l'appareil se plie entre les deux. */
    val twoPanes: Boolean get() = size.width >= Tokens.from || fold?.vertical == true
}

@Composable
internal fun rememberWindowShape(): WindowShape {
    val hinge = currentWindowAdaptiveInfoV2().windowPosture.hingeList.firstOrNull { it.isSeparating || it.isOccluding }
    // Le système donne la pliure à partir du coin de la fenêtre ; l'app commence sous l'heure et à côté de l'encoche.
    val insets = WindowInsets.safeDrawing
    val density = LocalDensity.current
    val corner = IntOffset(insets.getLeft(density, LocalLayoutDirection.current), insets.getTop(density))
    val fold = hinge?.let { WindowFold(it.bounds.roundToIntRect().translate(-corner.x, -corner.y), it.isVertical) }
    return WindowShape(LocalWindowInfo.current.containerDpSize, fold)
}
