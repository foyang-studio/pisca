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

    public object FloatingToolbar {
        public val height: Dp = 64.dp
        public val shape: PiscaShapeToken = PiscaShapeToken.Full
        public val offsetBottom: Dp = 16.dp
        public val itemSize: Dp = 48.dp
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
