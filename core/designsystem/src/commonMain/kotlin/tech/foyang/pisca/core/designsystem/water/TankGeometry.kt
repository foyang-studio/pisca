package tech.foyang.pisca.core.designsystem.water

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.TankTwin

/**
 * Où tombe chaque partie d'un bac dessiné, en pixels.
 *
 * L'échelle est la même pour tous les bacs d'une même taille de dessin, tant qu'ils tiennent dans la référence (150 × 100 cm) :
 * un petit bac paraît petit. Au-delà, le bac est réduit pour tenir, en gardant ses proportions. Un bac très plat ou très étroit
 * garde une épaisseur minimale, sans quoi on ne le verrait plus.
 *
 * @property water la face de l'eau, coupée devant.
 * @property lip de combien la surface recule vers le fond : l'ellipse d'un bac rond, le trapèze d'un bac rectangulaire.
 * @property rim le bord au-dessus de l'eau : fixe et identique pour tous, car la hauteur du bac n'est pas connue.
 */
internal class TankGeometry private constructor(
    val water: Rect,
    val lip: Float,
    val rim: Float,
) {
    companion object {
        fun of(
            outline: TankOutline,
            size: Size,
            density: Density,
        ): TankGeometry =
            with(density) {
                val rim = TankTwin.rim.toPx()
                val edge = TankTwin.margin.toPx() + TankTwin.bank.toPx()
                val deepest = minOf(TankTwin.maxPerspective.toPx(), size.height * TankTwin.MAX_PERSPECTIVE_SHARE)
                val room =
                    Size(
                        (size.width - 2 * edge).coerceAtLeast(1f),
                        (size.height - edge - TankTwin.margin.toPx() - rim - 2 * deepest).coerceAtLeast(1f),
                    )
                val floor = size.height - edge
                when (val known = outline.known) {
                    is TankOutline.Round -> {
                        val scale = scale(known.diameterCm, known.waterDepthCm, room)
                        val width = (known.diameterCm * scale).coerceIn(minOf(TankTwin.minWidth.toPx(), room.width), room.width)
                        val lip = minOf(width * TankTwin.ROUNDNESS, deepest)
                        TankGeometry(face(size, floor - lip, width, depth(known.waterDepthCm * scale, room)), lip, rim)
                    }

                    is TankOutline.Rectangular -> {
                        val scale = scale(known.lengthCm, known.waterDepthCm, room)
                        val width = (known.lengthCm * scale).coerceIn(minOf(TankTwin.minWidth.toPx(), room.width), room.width)
                        val lip = minOf(known.widthCm * scale * TankTwin.PERSPECTIVE, deepest, width * TankTwin.PERSPECTIVE)
                        TankGeometry(face(size, floor, width, depth(known.waterDepthCm * scale, room)), lip, rim)
                    }

                    TankOutline.Unknown -> {
                        TankGeometry(face(size, floor, room.width * TankTwin.UNKNOWN_SHARE, room.height * TankTwin.UNKNOWN_SHARE), 0f, rim)
                    }
                }
            }

        private fun scale(
            widthCm: Int,
            depthCm: Int,
            room: Size,
        ): Float =
            minOf(
                room.width / maxOf(widthCm, TankTwin.REFERENCE_WIDTH_CM),
                room.height / maxOf(depthCm, TankTwin.REFERENCE_DEPTH_CM),
            )

        private fun Density.depth(
            depth: Float,
            room: Size,
        ): Float = depth.coerceIn(minOf(TankTwin.minWater.toPx(), room.height), room.height)

        private fun face(
            size: Size,
            floor: Float,
            width: Float,
            depth: Float,
        ): Rect = Rect((size.width - width) / 2, floor - depth, (size.width + width) / 2, floor)
    }
}
