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

    object Splash {
        const val LONG_MAX_MS: Int = 1400
        const val SHORT_MAX_MS: Int = 700
        const val HANDOFF_MS: Int = 220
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

    object Haptics {
        val confirm: HapticKind = HapticKind.CONFIRM
        val reject: HapticKind = HapticKind.REJECT
        val tick: HapticKind = HapticKind.SEGMENT_FREQUENT_TICK
        val longPress: HapticKind = HapticKind.LONG_PRESS
    }
}
