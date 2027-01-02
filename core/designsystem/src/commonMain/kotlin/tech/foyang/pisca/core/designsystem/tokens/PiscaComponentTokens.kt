// GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main.
package tech.foyang.pisca.core.designsystem.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Tokens de composants (composants.md). */
public object PiscaComponentTokens {
    public object FeedButton {
        public val height: Dp = 56.dp
        public val minWidth: Dp = 120.dp
        public val shape: PiscaShapeToken = PiscaShapeToken.Full
        public val shapePressed: PiscaShapeToken = PiscaShapeToken.Medium
        public val doneShape: PiscaShapeToken = PiscaShapeToken.ExtraLarge
        public const val DISABLED_CONTAINER_OPACITY: Float = 0.12f
        public const val DISABLED_CONTENT_OPACITY: Float = 0.38f
    }

    public object QuickEntry {
        public val fabSize: Dp = 80.dp
        public val itemHeight: Dp = 56.dp
        public val shape: PiscaShapeToken = PiscaShapeToken.ExtraLarge
        public val menuItemShape: PiscaShapeToken = PiscaShapeToken.Full
    }

    public object AdvisorCard {
        public val shape: PiscaShapeToken = PiscaShapeToken.ExtraLarge
        public val padding: Dp = 20.dp
    }

    public object TaskRow {
        public val minHeight: Dp = 72.dp
        public val timeWidth: Dp = 56.dp
        public const val PAST_OPACITY: Float = 0.6f
    }

    public object RangeFigure {
        public const val TIGHT_BAND_SHARE: Float = 0.4f
        public const val WIDE_BAND_SHARE: Float = 0.85f
    }

    public object CostGauge {
        public val height: Dp = 12.dp
        public val shape: PiscaShapeToken = PiscaShapeToken.Full
        public const val ATTENTION_RATIO: Float = 0.85f
    }

    public object FigureRange {
        public const val BAND_OPACITY: Float = 0.28f
    }

    public object FloatingBar {
        public val itemHeight: Dp = 56.dp
        public val inset: Dp = 4.dp
        public val shape: PiscaShapeToken = PiscaShapeToken.Full
        public val stackedShape: PiscaShapeToken = PiscaShapeToken.ExtraLarge
        public val margin: Dp = 16.dp
        public val maxWidth: Dp = 480.dp
        public val sideItemHeight: Dp = 64.dp
        public val border: Dp = 1.dp
        public const val BORDER_OPACITY: Float = 0.14f
        public const val FILL_OPACITY: Float = 0.96f
        public const val COLUMNS: Int = 2
    }

    public object TankPanes {
        public val from: Dp = 640.dp
        public val listMin: Dp = 264.dp
        public val listMax: Dp = 400.dp
        public const val LIST_SHARE: Float = 0.4f
    }

    public object DayRibbon {
        public val height: Dp = 108.dp
        public val event: Dp = 32.dp
        public const val LANES: Int = 2
        public const val LANE_GAP_MINUTES: Int = 70
        public val nowMarker: Dp = 2.dp
    }

    public object TankTwin {
        public val shape: PiscaShapeToken = PiscaShapeToken.ExtraLarge
        public const val ASPECT: Float = 1.6f
        public val rim: Dp = 10.dp
        public val margin: Dp = 4.dp
        public val minWidth: Dp = 44.dp
        public val minWater: Dp = 26.dp
        public const val REFERENCE_WIDTH_CM: Int = 150
        public const val REFERENCE_DEPTH_CM: Int = 100
        public val wallThin: Dp = 4.dp
        public val wallThick: Dp = 9.dp
        public val bank: Dp = 12.dp
        public val net: Dp = 2.dp
        public val detail: Dp = 1.dp
        public val mesh: Dp = 10.dp
        public val maxPerspective: Dp = 18.dp
        public const val PERSPECTIVE: Float = 0.3f
        public const val ROUNDNESS: Float = 0.13f
        public const val INNER_WALL_OPACITY: Float = 0.4f
        public val maxFish: Dp = 84.dp
        public const val MAX_PERSPECTIVE_SHARE: Float = 0.08f
        public const val UNKNOWN_SHARE: Float = 0.72f
        public const val FISH_WIDTH_SHARE: Float = 0.64f
        public const val FISH_HEIGHT_SHARE: Float = 0.42f
        public const val FISH_FIN_OPACITY: Float = 0.65f
        public const val NET_OPACITY: Float = 0.45f
        public const val RIM_SHARE: Float = 0.6f
        public const val GLINT_LENGTH: Float = 0.09f
        public val bubble: Dp = 3.dp
        public const val BUBBLE_OPACITY: Float = 0.7f
    }

    public object WaterHeader {
        public val wave: Dp = 12.dp
        public const val RAYS: Int = 4
        public val rayWidth: Dp = 56.dp
        public const val RAY_OPACITY: Float = 0.14f
        public const val RAY_DIMMEST: Float = 0.35f
        public const val RAY_REACH: Float = 0.85f
        public const val RAY_TILT: Float = 16.0f
        public const val WAVES: Int = 2
        public const val FISH_SHARE: Float = 0.55f
        public const val FISH_TALL: Float = 0.8f
        public val fish: Dp = 132.dp
        public val fishMin: Dp = 40.dp
        public const val FISH_OPACITY: Float = 0.5f
    }

    public object Welcome {
        public val compactBelow: Dp = 720.dp
        public val keyboardBelow: Dp = 520.dp
        public val pinnedFrom: Dp = 320.dp
        public val picture: Dp = 208.dp
        public val pictureCompact: Dp = 120.dp
        public val pictureCard: Dp = 88.dp
    }

    public object DayDrop {
        public val size: Dp = 40.dp
        public val icon: Dp = 20.dp
        public val outline: Dp = 2.dp
        public val minWidth: Dp = 56.dp
    }

    public object PaletteSwatch {
        public val size: Dp = 52.dp
        public val ring: Dp = 3.dp
        public val shape: PiscaShapeToken = PiscaShapeToken.Full
        public val selectedShape: PiscaShapeToken = PiscaShapeToken.Large
        public val check: Dp = 28.dp
        public val minHeight: Dp = 96.dp
        public const val DISABLED_OPACITY: Float = 0.38f
        public const val WALLPAPER_SHARE: Float = 0.28f
    }

    public object WaterChoice {
        public val ring: Dp = 3.dp
        public val gap: Dp = 3.dp
        public val shape: PiscaShapeToken = PiscaShapeToken.ExtraLarge
        public val selectedShape: PiscaShapeToken = PiscaShapeToken.Large
        public val check: Dp = 28.dp
        public val minHeight: Dp = 96.dp
        public const val COLUMNS: Int = 2
    }

    public object GrowthChart {
        public val height: Dp = 240.dp
        public val point: Dp = 8.dp
        public val flaggedPoint: Dp = 12.dp
        public val flaggedRing: Dp = 3.dp
        public val guide: Dp = 1.dp
        public const val BAND_OPACITY: Float = 0.45f
        public const val AXIS_LABELS: Int = 5
        public const val AXIS_LABELS_LARGE: Int = 3
        public const val SPARSE_LABELS_FROM_SCALE: Float = 1.5f
    }
}
