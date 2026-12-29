package tech.foyang.pisca.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import tech.foyang.pisca.core.designsystem.color.PiscaDomainColors
import tech.foyang.pisca.core.designsystem.color.PiscaSceneryColors
import tech.foyang.pisca.core.designsystem.color.domainColors
import tech.foyang.pisca.core.designsystem.color.rememberWallpaperSeed
import tech.foyang.pisca.core.designsystem.color.resolveColorScheme
import tech.foyang.pisca.core.designsystem.color.resolveScenery
import tech.foyang.pisca.core.designsystem.motion.LocalReducedMotion
import tech.foyang.pisca.core.designsystem.motion.PiscaMotion
import tech.foyang.pisca.core.designsystem.motion.rememberSystemReducedMotion
import tech.foyang.pisca.core.designsystem.shape.piscaShapes
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens
import tech.foyang.pisca.core.designsystem.tokens.domainLight
import tech.foyang.pisca.core.designsystem.tokens.staticScenery
import tech.foyang.pisca.core.designsystem.type.PiscaNumericStyles
import tech.foyang.pisca.core.designsystem.type.appTextScale
import tech.foyang.pisca.core.designsystem.type.piscaNumericStyles
import tech.foyang.pisca.core.designsystem.type.piscaTypography
import tech.foyang.pisca.core.designsystem.type.rememberFontFamilies

/**
 * Le thème de Pisca : palette (dont la Dynamique), accord typographique, mode, taille du texte et mouvement.
 *
 * @param palette choisie par appareil (Paramètres → Apparence) ; la Dynamique retombe sur la
 *   palette par défaut quand la plateforme ne donne pas de couleurs de fond d'écran.
 * @param typePairing choisi par appareil, comme la palette : il échange les familles, jamais l'échelle.
 * @param textScale taille du texte de l'app, bornée aux pas des tokens, multipliée par la taille système ;
 *   le produit est plafonné à 200 % (tokens.md §6.2). Voir [appTextScale].
 * @param reducedMotion interrupteur de l'app ; le réglage système produit le même effet.
 */
@Composable
public fun PiscaTheme(
    palette: PiscaPalette = PiscaPalette.Default,
    typePairing: PiscaTypePairing = PiscaTypePairing.Default,
    darkTheme: Boolean = isSystemInDarkTheme(),
    textScale: Float = TextScaleTokens.DEFAULT,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    ConfiguredPiscaTheme(
        palette = palette,
        typePairing = typePairing,
        darkTheme = darkTheme,
        textScale = textScale,
        reducedMotion = reducedMotion || rememberSystemReducedMotion(),
        dynamicSeed = if (palette == PiscaPalette.Dynamic) rememberWallpaperSeed() else null,
        content = content,
    )
}

/** Le thème avec ses entrées de plateforme fournies : les tests d'image simulent ainsi un fond d'écran. */
@Composable
internal fun ConfiguredPiscaTheme(
    palette: PiscaPalette,
    typePairing: PiscaTypePairing,
    darkTheme: Boolean,
    textScale: Float,
    reducedMotion: Boolean,
    dynamicSeed: Color?,
    content: @Composable () -> Unit,
) {
    val colorScheme = remember(palette, darkTheme, dynamicSeed) { resolveColorScheme(palette, darkTheme, dynamicSeed) }
    val scenery = remember(palette, darkTheme, dynamicSeed) { resolveScenery(palette, darkTheme, dynamicSeed) }
    val families = rememberFontFamilies(typePairing)
    val motion = remember(reducedMotion) { PiscaMotion(reduced = reducedMotion) }
    val fontScale = LocalDensity.current.fontScale
    val scale = appTextScale(textScale, fontScale)
    CompositionLocalProvider(
        LocalPiscaDomainColors provides domainColors(darkTheme),
        LocalPiscaScenery provides scenery,
        LocalPiscaNumericStyles provides remember(families, scale) { piscaNumericStyles(families, scale) },
        LocalPiscaMotion provides motion,
        LocalPiscaDark provides darkTheme,
        LocalPiscaEnlarged provides (scale * fontScale >= TextScaleTokens.SINGLE_COLUMN),
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            motionScheme = motion.motionScheme,
            shapes = piscaShapes(),
            typography = remember(families, scale) { piscaTypography(families, scale) },
            content = content,
        )
    }
}

/** Ce que Pisca ajoute à MaterialTheme : les couleurs du métier, le décor, les chiffres et le mouvement. */
public object PiscaTheme {
    public val domain: PiscaDomainColors
        @Composable @ReadOnlyComposable
        get() = LocalPiscaDomainColors.current

    /** L'eau de l'en-tête et les bacs dessinés, à la couleur de la palette. */
    public val scenery: PiscaSceneryColors
        @Composable @ReadOnlyComposable
        get() = LocalPiscaScenery.current

    public val numeric: PiscaNumericStyles
        @Composable @ReadOnlyComposable
        get() = LocalPiscaNumericStyles.current

    public val motion: PiscaMotion
        @Composable @ReadOnlyComposable
        get() = LocalPiscaMotion.current

    /** Le thème sombre est actif : un thème imbriqué (aperçu d'un réglage) le reprend. */
    public val dark: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalPiscaDark.current

    /** Le texte est très grossi (taille de l'app × taille du téléphone, à partir de 150 %) : une mise en page large couperait ses mots. */
    public val enlarged: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalPiscaEnlarged.current
}

private val LocalPiscaDomainColors = staticCompositionLocalOf { domainLight }
private val LocalPiscaScenery = staticCompositionLocalOf { staticScenery(PiscaPalette.Default, dark = false) }
private val LocalPiscaNumericStyles =
    staticCompositionLocalOf<PiscaNumericStyles> { error("PiscaTheme absent : les styles des chiffres n'existent qu'à l'intérieur") }
private val LocalPiscaMotion = staticCompositionLocalOf { PiscaMotion(reduced = false) }
private val LocalPiscaDark = staticCompositionLocalOf { false }
private val LocalPiscaEnlarged = staticCompositionLocalOf { false }
