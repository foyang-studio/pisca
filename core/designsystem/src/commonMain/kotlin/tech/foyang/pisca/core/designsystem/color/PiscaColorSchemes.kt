package tech.foyang.pisca.core.designsystem.color

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.domainDark
import tech.foyang.pisca.core.designsystem.tokens.domainLight
import tech.foyang.pisca.core.designsystem.tokens.staticColorScheme
import tech.foyang.pisca.core.designsystem.tokens.staticScenery

/**
 * Le schéma appliqué. La Dynamique demande une couleur source ; sans elle (Android 11 et moins,
 * desktop, web), la palette par défaut s'applique, comme le dit tokens.md §2.4.
 */
internal fun resolveColorScheme(
    palette: PiscaPalette,
    dark: Boolean,
    dynamicSeed: Color?,
): ColorScheme =
    if (palette == PiscaPalette.Dynamic && dynamicSeed != null) {
        dynamicColorScheme(dynamicSeed, dark)
    } else {
        staticColorScheme(if (palette == PiscaPalette.Dynamic) PiscaPalette.Default else palette, dark)
    }

/** Le décor appliqué, avec le même repli que [resolveColorScheme] : l'eau d'une palette n'accompagne jamais une autre. */
internal fun resolveScenery(
    palette: PiscaPalette,
    dark: Boolean,
    dynamicSeed: Color?,
): PiscaSceneryColors =
    if (palette == PiscaPalette.Dynamic && dynamicSeed != null) {
        dynamicScenery(dynamicSeed, dark)
    } else {
        staticScenery(if (palette == PiscaPalette.Dynamic) PiscaPalette.Default else palette, dark)
    }

/** Le domaine ne dépend que du mode : il est le même dans toutes les palettes. */
internal fun domainColors(dark: Boolean): PiscaDomainColors = if (dark) domainDark else domainLight
