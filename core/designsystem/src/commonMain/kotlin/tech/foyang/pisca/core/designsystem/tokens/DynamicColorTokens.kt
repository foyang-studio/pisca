// GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main.
package tech.foyang.pisca.core.designsystem.tokens

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import tech.foyang.pisca.core.designsystem.color.RampSpec

/** Les rampes qu'un schéma lit. tertiary et error sont communes ; les autres viennent de la couleur source. */
internal enum class RampName {
    Error,
    Neutral,
    NeutralVariant,
    Primary,
    Secondary,
    Tertiary,
}

/** Tons Material (L* CIELAB) de chaque rampe. */
internal val rampTones: List<Int> =
    listOf(
        0,
        4,
        6,
        10,
        12,
        17,
        20,
        22,
        24,
        30,
        35,
        40,
        50,
        60,
        70,
        80,
        87,
        90,
        92,
        94,
        95,
        96,
        98,
        100,
    )

internal val sharedTertiaryRamp: Map<Int, Color> =
    mapOf(
        0 to Color(0xFF000000),
        4 to Color(0xFF1E0503),
        6 to Color(0xFF260805),
        10 to Color(0xFF340D07),
        12 to Color(0xFF3B0F08),
        17 to Color(0xFF4C140B),
        20 to Color(0xFF57180D),
        22 to Color(0xFF5E1A0E),
        24 to Color(0xFF651D0F),
        30 to Color(0xFF7C2412),
        35 to Color(0xFF8F2A14),
        40 to Color(0xFFA13419),
        50 to Color(0xFFBE4F32),
        60 to Color(0xFFDC6B4A),
        70 to Color(0xFFF38B6A),
        80 to Color(0xFFF8B49D),
        87 to Color(0xFFF9D0C1),
        90 to Color(0xFFFADBD0),
        92 to Color(0xFFFBE2DA),
        94 to Color(0xFFFBEAE3),
        95 to Color(0xFFFCEDE8),
        96 to Color(0xFFFCF1ED),
        98 to Color(0xFFFEF8F6),
        100 to Color(0xFFFFFFFF),
    )

internal val sharedErrorRamp: Map<Int, Color> =
    mapOf(
        0 to Color(0xFF000000),
        4 to Color(0xFF1D050E),
        6 to Color(0xFF250713),
        10 to Color(0xFF320B1B),
        12 to Color(0xFF390D1F),
        17 to Color(0xFF4A112A),
        20 to Color(0xFF551330),
        22 to Color(0xFF5D1435),
        24 to Color(0xFF641539),
        30 to Color(0xFF7C1947),
        35 to Color(0xFF901B52),
        40 to Color(0xFF9F295E),
        50 to Color(0xFFBD4677),
        60 to Color(0xFFDB6191),
        70 to Color(0xFFF480AB),
        80 to Color(0xFFF8AEC6),
        87 to Color(0xFFF9CCDA),
        90 to Color(0xFFFAD8E2),
        92 to Color(0xFFFAE0E8),
        94 to Color(0xFFFBE8EE),
        95 to Color(0xFFFCECF1),
        96 to Color(0xFFFCF0F3),
        98 to Color(0xFFFEF7F9),
        100 to Color(0xFFFFFFFF),
    )

/** Table des rôles (schéma Material 3 de 2023), commune à toutes les palettes. */
internal fun schemeFromRamps(
    dark: Boolean,
    tone: (RampName, Int) -> Color,
): ColorScheme = if (dark) darkSchemeFromRamps(tone) else lightSchemeFromRamps(tone)

private fun lightSchemeFromRamps(tone: (RampName, Int) -> Color): ColorScheme =
    lightColorScheme(
        primary = tone(RampName.Primary, 40),
        onPrimary = tone(RampName.Primary, 100),
        primaryContainer = tone(RampName.Primary, 90),
        onPrimaryContainer = tone(RampName.Primary, 10),
        secondary = tone(RampName.Secondary, 40),
        onSecondary = tone(RampName.Secondary, 100),
        secondaryContainer = tone(RampName.Secondary, 90),
        onSecondaryContainer = tone(RampName.Secondary, 10),
        tertiary = tone(RampName.Tertiary, 40),
        onTertiary = tone(RampName.Tertiary, 100),
        tertiaryContainer = tone(RampName.Tertiary, 90),
        onTertiaryContainer = tone(RampName.Tertiary, 10),
        error = tone(RampName.Error, 40),
        onError = tone(RampName.Error, 100),
        errorContainer = tone(RampName.Error, 90),
        onErrorContainer = tone(RampName.Error, 10),
        surface = tone(RampName.Neutral, 98),
        surfaceDim = tone(RampName.Neutral, 87),
        surfaceBright = tone(RampName.Neutral, 98),
        surfaceContainerLowest = tone(RampName.Neutral, 100),
        surfaceContainerLow = tone(RampName.Neutral, 96),
        surfaceContainer = tone(RampName.Neutral, 94),
        surfaceContainerHigh = tone(RampName.Neutral, 92),
        surfaceContainerHighest = tone(RampName.Neutral, 90),
        onSurface = tone(RampName.Neutral, 10),
        onSurfaceVariant = tone(RampName.NeutralVariant, 30),
        outline = tone(RampName.NeutralVariant, 50),
        outlineVariant = tone(RampName.NeutralVariant, 80),
        inverseSurface = tone(RampName.Neutral, 20),
        inverseOnSurface = tone(RampName.Neutral, 95),
        inversePrimary = tone(RampName.Primary, 80),
        scrim = tone(RampName.Neutral, 0),
        background = tone(RampName.Neutral, 98),
        onBackground = tone(RampName.Neutral, 10),
        surfaceVariant = tone(RampName.NeutralVariant, 90),
        surfaceTint = tone(RampName.Primary, 40),
        primaryFixed = tone(RampName.Primary, 90),
        primaryFixedDim = tone(RampName.Primary, 80),
        onPrimaryFixed = tone(RampName.Primary, 10),
        onPrimaryFixedVariant = tone(RampName.Primary, 30),
        secondaryFixed = tone(RampName.Secondary, 90),
        secondaryFixedDim = tone(RampName.Secondary, 80),
        onSecondaryFixed = tone(RampName.Secondary, 10),
        onSecondaryFixedVariant = tone(RampName.Secondary, 30),
        tertiaryFixed = tone(RampName.Tertiary, 90),
        tertiaryFixedDim = tone(RampName.Tertiary, 80),
        onTertiaryFixed = tone(RampName.Tertiary, 10),
        onTertiaryFixedVariant = tone(RampName.Tertiary, 30),
    )

private fun darkSchemeFromRamps(tone: (RampName, Int) -> Color): ColorScheme =
    darkColorScheme(
        primary = tone(RampName.Primary, 80),
        onPrimary = tone(RampName.Primary, 20),
        primaryContainer = tone(RampName.Primary, 30),
        onPrimaryContainer = tone(RampName.Primary, 90),
        secondary = tone(RampName.Secondary, 80),
        onSecondary = tone(RampName.Secondary, 20),
        secondaryContainer = tone(RampName.Secondary, 30),
        onSecondaryContainer = tone(RampName.Secondary, 90),
        tertiary = tone(RampName.Tertiary, 80),
        onTertiary = tone(RampName.Tertiary, 20),
        tertiaryContainer = tone(RampName.Tertiary, 30),
        onTertiaryContainer = tone(RampName.Tertiary, 90),
        error = tone(RampName.Error, 80),
        onError = tone(RampName.Error, 20),
        errorContainer = tone(RampName.Error, 30),
        onErrorContainer = tone(RampName.Error, 90),
        surface = tone(RampName.Neutral, 6),
        surfaceDim = tone(RampName.Neutral, 6),
        surfaceBright = tone(RampName.Neutral, 24),
        surfaceContainerLowest = tone(RampName.Neutral, 4),
        surfaceContainerLow = tone(RampName.Neutral, 10),
        surfaceContainer = tone(RampName.Neutral, 12),
        surfaceContainerHigh = tone(RampName.Neutral, 17),
        surfaceContainerHighest = tone(RampName.Neutral, 22),
        onSurface = tone(RampName.Neutral, 90),
        onSurfaceVariant = tone(RampName.NeutralVariant, 80),
        outline = tone(RampName.NeutralVariant, 60),
        outlineVariant = tone(RampName.NeutralVariant, 30),
        inverseSurface = tone(RampName.Neutral, 90),
        inverseOnSurface = tone(RampName.Neutral, 20),
        inversePrimary = tone(RampName.Primary, 40),
        scrim = tone(RampName.Neutral, 0),
        background = tone(RampName.Neutral, 6),
        onBackground = tone(RampName.Neutral, 90),
        surfaceVariant = tone(RampName.NeutralVariant, 30),
        surfaceTint = tone(RampName.Primary, 80),
        primaryFixed = tone(RampName.Primary, 90),
        primaryFixedDim = tone(RampName.Primary, 80),
        onPrimaryFixed = tone(RampName.Primary, 10),
        onPrimaryFixedVariant = tone(RampName.Primary, 30),
        secondaryFixed = tone(RampName.Secondary, 90),
        secondaryFixedDim = tone(RampName.Secondary, 80),
        onSecondaryFixed = tone(RampName.Secondary, 10),
        onSecondaryFixedVariant = tone(RampName.Secondary, 30),
        tertiaryFixed = tone(RampName.Tertiary, 90),
        tertiaryFixedDim = tone(RampName.Tertiary, 80),
        onTertiaryFixed = tone(RampName.Tertiary, 10),
        onTertiaryFixedVariant = tone(RampName.Tertiary, 30),
    )

/** Paramètres du générateur pour la Dynamique (tokens.py, DYNAMIC_TEMPLATE et DYNAMIC_KEYS). */
internal object DynamicColorTokens {
    const val MIN_SDK: Int = 31
    const val KEY_TONE: Int = 40
    const val SECONDARY_MAX_CHROMA: Double = 0.04
    const val NEUTRAL_KEY_TONE: Int = 20
    const val NEUTRAL_KEY_CHROMA: Double = 0.02

    /** Fond d'écran d'exemple des maquettes : la galerie et les tests d'image simulent la Dynamique avec lui. */
    val previewSeed: Color = Color(0xFF6E5A8A)

    const val NEUTRAL_CHROMA: Double = 0.012
    const val NEUTRAL_VARIANT_CHROMA: Double = 0.022
    val primary: RampSpec = RampSpec(peak = 0.92, floor = 0.7, shiftDegrees = 6.0, cap = 0.12, taper = 1.1)
    val secondary: RampSpec = RampSpec(peak = 0.6, floor = 0.62, shiftDegrees = 4.0, cap = 0.05, taper = 1.0)
}
