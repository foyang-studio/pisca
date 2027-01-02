package tech.foyang.pisca.core.ui.tank

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tech.foyang.pisca.core.designsystem.water.DrawnTank
import tech.foyang.pisca.core.designsystem.water.TankMaterial
import tech.foyang.pisca.core.designsystem.water.TankOutline
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.designsystem.water.rememberWaterClock
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType

/**
 * Le dessin d'un bac de la ferme : sa forme et sa matière, telles que saisies. TalkBack l'ignore, les mots sont à côté.
 *
 * @param stocked vrai si un lot est en cours : pas de silure dans un bac dit sans lot (ADR-016). À l'accueil, qui ne parle pas
 *   encore de lot, ils restent un décor.
 */
@Composable
public fun TankPicture(
    shape: TankShape,
    type: TankType,
    stocked: Boolean,
    modifier: Modifier = Modifier,
    onWater: Boolean = false,
    clock: WaterClock = rememberWaterClock(),
) {
    DrawnTank(shape.outline(), type.material(), modifier, stocked, onWater, clock)
}

internal fun TankShape.outline(): TankOutline =
    when (this) {
        is TankShape.Rectangular -> TankOutline.Rectangular(lengthCm, widthCm, waterDepthCm)
        is TankShape.Round -> TankOutline.Round(diameterCm, waterDepthCm)
        is TankShape.Known -> TankOutline.Unknown
    }

internal fun TankType.material(): TankMaterial =
    when (this) {
        TankType.Tarp -> TankMaterial.Tarp
        TankType.Concrete -> TankMaterial.Concrete
        TankType.Plastic -> TankMaterial.Plastic
        TankType.Pond -> TankMaterial.Pond
        TankType.Cage -> TankMaterial.Cage
    }
