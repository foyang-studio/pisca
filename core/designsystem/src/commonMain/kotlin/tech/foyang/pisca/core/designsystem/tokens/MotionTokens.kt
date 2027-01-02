// GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main.
package tech.foyang.pisca.core.designsystem.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tech.foyang.pisca.core.designsystem.motion.HapticKind
import tech.foyang.pisca.core.designsystem.motion.SpringToken

/** Ressorts et chorégraphie (mouvement.md). Les durées sont des plafonds, jamais des attentes. */
internal object MotionTokens {
    object Expressive {
        val fastSpatial: SpringToken = SpringToken(dampingRatio = 0.6f, stiffness = 800.0f)
        val defaultSpatial: SpringToken = SpringToken(dampingRatio = 0.8f, stiffness = 380.0f)
        val slowSpatial: SpringToken = SpringToken(dampingRatio = 0.8f, stiffness = 200.0f)
        val fastEffects: SpringToken = SpringToken(dampingRatio = 1.0f, stiffness = 3800.0f)
        val defaultEffects: SpringToken = SpringToken(dampingRatio = 1.0f, stiffness = 1600.0f)
        val slowEffects: SpringToken = SpringToken(dampingRatio = 1.0f, stiffness = 800.0f)
    }

    object Standard {
        val fastSpatial: SpringToken = SpringToken(dampingRatio = 0.9f, stiffness = 1400.0f)
        val defaultSpatial: SpringToken = SpringToken(dampingRatio = 0.9f, stiffness = 700.0f)
        val slowSpatial: SpringToken = SpringToken(dampingRatio = 0.9f, stiffness = 300.0f)
    }

    object Choreography {
        const val STAGGER_MS: Int = 30
        const val STAGGER_MAX_ITEMS: Int = 6
        val rise: Dp = 16.dp
        const val COUNT_MAX_MS: Int = 600
        const val CELEBRATION_MAX_MS: Int = 900
        const val SKELETON_DELAY_MS: Int = 300
        const val SHIMMER_MS: Int = 1400
        const val AMBIENT_LOOPS: Int = 2
        const val AMBIENT_LOOP_MS: Int = 4000
        const val PRESS_SCALE: Float = 0.96f
        const val BACK_SCALE_MIN: Float = 0.9f
        const val CHANGE_CHIP_HOLD_MS: Int = 2000
    }

    object Waits {
        const val UNDO_MS: Int = 10000
        const val REFRESH_MS: Int = 60000
    }

    object Splash {
        const val LONG_MAX_MS: Int = 3200
        const val SHORT_MAX_MS: Int = 2000
        const val HANDOFF_MS: Int = 220
        const val FIRST_SCREEN_MAX_MS: Int = 5000
        const val SIGNATURE_DELAY_MS: Int = 380
        const val LETTER_STAGGER_MS: Int = 40
        val rise: Dp = 24.dp
        val icon: Dp = 160.dp
        val wordmark: TextUnit = 56.sp
        const val WORDMARK_SP_LARGE: Int = 72
        val mark: Dp = 96.dp
        const val HOLD_PULSE_MS: Int = 1200
        val signatureTracking: TextUnit = 3.sp
        const val WORDMARK_TRACKING: Float = -0.035f
    }

    object Goutte {
        const val GLOW_END: Float = 0.5f
        const val GLOW_HEIGHT: Float = 0.85f
        const val GLOW_ALPHA: Float = 0.45f
        const val GLOW_REACH: Float = 0.55f
        const val CAUSTICS_LONG: Float = 0.26f
        const val CAUSTICS_SHORT: Float = 0.35f
        const val CAUSTICS_END: Float = 0.45f
        const val CAUSTIC_CELL_UNITS: Float = 2.5f
        const val CAUSTIC_STEP: Float = 0.2f
        const val CAUSTIC_SHARPNESS: Float = 3.5f
        const val CAUSTICS_FRAME_BUDGET_MS: Int = 34
        const val CAUSTICS_DROPPED_FRAMES: Int = 3
        const val SILURES_DROPPED_FRAMES: Int = 6
        const val SILURES_FROZEN_FRAMES: Int = 2
        const val SILURES_LEAVE_MS: Int = 400
        const val FROZEN_FRAME_MS: Int = 700
        const val BUBBLES_START: Float = 0.1f
        const val BUBBLES_END: Float = 0.5f
        const val BUBBLE_DENSITY: Float = 0.32f
        const val BUBBLE_RADIUS_RANGE: Float = 3.0f
        const val BUBBLE_SPEED_MIN: Float = 0.02f
        const val BUBBLE_SPEED_RANGE: Float = 0.05f
        const val BUBBLE_DEPTH_MIN: Float = 0.4f
        const val BUBBLE_SWAY_MS: Int = 600
        const val BUBBLE_SWAY: Float = 3.0f
        const val BUBBLE_ALPHA: Float = 0.55f
        const val BUBBLE_STROKE: Float = 0.35f
        const val BUBBLE_SHINE: Float = 0.6f
        const val BUBBLE_SHINE_SIZE: Float = 0.25f
        const val BUBBLE_SHINE_SHIFT: Float = 0.3f
        const val RING_COUNT: Int = 3
        const val RING_STAGGER: Float = 0.1f
        const val RING_LENGTH: Float = 0.6f
        const val RING_REACH: Float = 0.6f
        const val RING_ALPHA: Float = 0.55f
        const val RING_STROKE: Float = 0.5f
        const val RING_INNER: Float = 0.9f
        const val RING_INNER_ALPHA: Float = 0.45f
        const val RING_INNER_STROKE: Float = 0.2f
        const val MARK_START: Float = 0.2f
        const val MARK_END: Float = 0.62f
        const val SHORT_MARK_END: Float = 0.8f
        const val MONOGRAM_SCALE: Float = 0.84f
        const val ICON_UNITS: Float = 80.0f
        const val MIN_STRENGTH: Float = 0.01f
        const val FALL_START: Float = 0.46f
        const val LAND: Float = 0.74f
        const val SHORT_DROP_START: Float = 0.4f
        const val SHORT_DROP_END: Float = 0.8f
        const val DROP_ROTATION: Float = -45.0f
        const val DOT_HEIGHT: Float = 0.12f
        const val DOT_SIZE: Float = 0.2f
        const val FALL_NARROW: Float = 0.15f
        const val FALL_STRETCH: Float = 0.45f
        const val SQUASH: Float = 0.35f
        const val SPLASH_DROP: Float = 0.4f
        const val SPLASH_FROM: Float = 0.6f
        const val SPLASH_TO: Float = 5.0f
        const val SPLASH_ALPHA: Float = 0.8f
        const val SPLASH_FLATTEN: Float = 0.32f
        const val GLINT_REACH: Float = 4.0f
        const val GLINT_ALPHA: Float = 0.6f
        const val SONAR_REACH: Float = 2.2f
        const val SONAR_ALPHA: Float = 0.5f
        const val LETTERS: Float = 0.36f
        const val SHORT_LETTERS: Float = 0.1f
        const val SHORT_DETAILS: Float = 0.3f
        const val DETAILS_LATEST: Float = 0.85f
        const val DETAILS_RISE: Float = 0.5f
        const val DIP_LENGTH: Float = 0.16f
        const val DIP_DEPTH: Float = 0.3f
    }

    object Silures {
        const val CLOCK_START_MS: Int = 350
        const val CLOCK_START_SHORT_MS: Int = 1650
        const val STILL_MS: Int = 2400
        const val ENTER: Float = 0.18f
        const val ENTER_SHORT: Float = 0.2f
        const val SCATTER_START: Float = 0.74f
        const val SCATTER_START_SHORT: Float = 0.75f
        const val SCATTER_SHORT: Float = 0.6f
        const val SPINE_STEPS: Int = 26
        const val WAVE_LAG: Float = 5.2f
        const val WAVE_RATE: Float = 7.0f
        const val WAVE_PHASE: Float = 3.0f
        const val WAVE_BASE: Float = 0.012f
        const val WAVE_TAIL: Float = 0.1f
        const val DRIFT: Float = 0.16f
        const val DRIFT_RATE: Float = 0.9f
        const val SCATTER_REACH: Float = 0.42f
        const val SCATTER_TURN: Float = 1.1f
        const val SCATTER_WAVE: Float = 16.0f
        const val SCATTER_BEAT: Float = 1.1f
        const val SCATTER_FADE: Float = 0.4f
        const val ALPHA_FAR: Float = 0.55f
        const val ALPHA_NEAR: Float = 0.95f
        const val TAIL_LENGTH: Float = 0.13f
        const val TAIL_SHOULDER: Float = 0.1f
        const val TAIL_WIDTH: Float = 0.03f
        const val SNOUT: Float = 0.035f
        const val SHADOW_X: Float = 0.05f
        const val SHADOW_Y: Float = 0.09f
        const val SHADOW_ALPHA: Float = 0.35f
        const val DORSAL_WIDTH: Float = 0.012f
        const val BARBEL_WIDTH: Float = 0.007f
        const val BARBEL_ALPHA: Float = 0.4f
        const val EYE_ALPHA: Float = 0.8f
        const val EYE_SIZE: Float = 0.009f
        const val EYE_X: Float = 0.055f
        const val EYE_Y: Float = 0.068f
        const val FIN_BEAT: Float = 0.02f
        const val FIN_RATE: Float = 0.6f
        const val BARBEL_RATE: Float = 0.5f
    }

    object Vivier {
        const val TAIL_BEATS: Int = 14
        const val TAIL_SQUEEZE: Float = 0.4f
        const val GLINTS: Int = 2
        const val WAVE_TURNS: Int = 2
        const val RAY_BEATS: Int = 2
        const val TURN_SHARPNESS: Float = 4.0f
        const val BOB: Float = 0.03f
        const val REACH: Float = 0.85f
        const val GLINT_SWAY: Float = 0.08f
        const val BUBBLES: Int = 5
        const val BUBBLE_RISES: Int = 2
    }

    object Haptics {
        val confirm: HapticKind = HapticKind.CONFIRM
        val reject: HapticKind = HapticKind.REJECT
        val tick: HapticKind = HapticKind.SEGMENT_FREQUENT_TICK
        val longPress: HapticKind = HapticKind.LONG_PRESS
    }
}
