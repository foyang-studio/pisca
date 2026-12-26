// GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main.
package tech.foyang.pisca.core.designsystem.tokens

import tech.foyang.pisca.core.designsystem.type.FontRole
import tech.foyang.pisca.core.designsystem.type.TypeToken

/** Échelle typographique (tailles en sp). */
internal object TypeScaleTokens {
    val displayLarge: TypeToken =
        TypeToken(font = FontRole.Display, weight = 600, size = 57, line = 64, tracking = -0.25f, tabular = false)
    val displayMedium: TypeToken =
        TypeToken(font = FontRole.Display, weight = 600, size = 45, line = 52, tracking = 0.0f, tabular = false)
    val displaySmall: TypeToken =
        TypeToken(font = FontRole.Display, weight = 600, size = 36, line = 44, tracking = 0.0f, tabular = false)
    val headlineLarge: TypeToken =
        TypeToken(font = FontRole.Display, weight = 600, size = 32, line = 40, tracking = 0.0f, tabular = false)
    val headlineMedium: TypeToken =
        TypeToken(font = FontRole.Display, weight = 600, size = 28, line = 36, tracking = 0.0f, tabular = false)
    val headlineSmall: TypeToken =
        TypeToken(font = FontRole.Display, weight = 600, size = 24, line = 32, tracking = 0.0f, tabular = false)
    val titleLarge: TypeToken =
        TypeToken(font = FontRole.Display, weight = 600, size = 22, line = 28, tracking = 0.0f, tabular = false)
    val titleMedium: TypeToken =
        TypeToken(font = FontRole.Text, weight = 600, size = 16, line = 24, tracking = 0.15f, tabular = false)
    val titleSmall: TypeToken =
        TypeToken(font = FontRole.Text, weight = 600, size = 14, line = 20, tracking = 0.1f, tabular = false)
    val bodyLarge: TypeToken =
        TypeToken(font = FontRole.Text, weight = 400, size = 16, line = 24, tracking = 0.5f, tabular = false)
    val bodyMedium: TypeToken =
        TypeToken(font = FontRole.Text, weight = 400, size = 14, line = 20, tracking = 0.25f, tabular = false)
    val bodySmall: TypeToken =
        TypeToken(font = FontRole.Text, weight = 400, size = 12, line = 16, tracking = 0.4f, tabular = false)
    val labelLarge: TypeToken =
        TypeToken(font = FontRole.Text, weight = 600, size = 14, line = 20, tracking = 0.1f, tabular = false)
    val labelMedium: TypeToken =
        TypeToken(font = FontRole.Text, weight = 600, size = 12, line = 16, tracking = 0.5f, tabular = false)
    val labelSmall: TypeToken =
        TypeToken(font = FontRole.Text, weight = 600, size = 11, line = 16, tracking = 0.5f, tabular = false)
}

/** Chiffres, nommés par importance. Tous en chiffres tabulaires. */
internal object NumericTokens {
    val moneyHero: TypeToken =
        TypeToken(font = FontRole.Display, weight = 700, size = 48, line = 56, tracking = -0.5f, tabular = true)
    val moneyLarge: TypeToken =
        TypeToken(font = FontRole.Display, weight = 600, size = 32, line = 40, tracking = -0.25f, tabular = true)
    val moneyMedium: TypeToken =
        TypeToken(font = FontRole.Display, weight = 600, size = 22, line = 28, tracking = 0.0f, tabular = true)
    val moneySmall: TypeToken =
        TypeToken(font = FontRole.Text, weight = 600, size = 16, line = 24, tracking = 0.0f, tabular = true)
    val figureRange: TypeToken =
        TypeToken(font = FontRole.Text, weight = 500, size = 14, line = 20, tracking = 0.1f, tabular = true)
    val clock: TypeToken =
        TypeToken(font = FontRole.Display, weight = 600, size = 14, line = 20, tracking = 0.2f, tabular = true)
}

/** Taille du texte dans l'app, multipliée par la taille système ; publique pour les previews à 200 % des autres modules. */
public object TextScaleTokens {
    public const val DEFAULT: Float = 1.0f
    public const val MAX_COMBINED: Float = 2.0f

    /** Au-delà de cette taille cumulée, deux cartes côte à côte coupent leurs mots : une par ligne. */
    internal const val SINGLE_COLUMN: Float = 1.5f
    internal val steps: List<Float> = listOf(0.85f, 0.92f, 1.0f, 1.08f, 1.15f, 1.3f)
}
