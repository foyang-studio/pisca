// GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main.
package tech.foyang.pisca.core.designsystem.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Espacements (grille de 4). */
public object PiscaSpacing {
    public val space0: Dp = 0.dp
    public val space1: Dp = 4.dp
    public val space2: Dp = 8.dp
    public val space3: Dp = 12.dp
    public val space4: Dp = 16.dp
    public val space5: Dp = 20.dp
    public val space6: Dp = 24.dp
    public val space8: Dp = 32.dp
    public val space10: Dp = 40.dp
    public val space12: Dp = 48.dp
    public val space16: Dp = 64.dp
}

/** Élévations. La profondeur se dit par la teinte de surface. */
public object PiscaElevation {
    public val level0: Dp = 0.dp
    public val level1: Dp = 1.dp
    public val level2: Dp = 3.dp
    public val level3: Dp = 6.dp
    public val level4: Dp = 8.dp
    public val level5: Dp = 12.dp
}

/** Épaisseurs de trait partagées par plusieurs composants. */
public object PiscaStroke {
    public val accent: Dp = 4.dp
    public val emphasis: Dp = 3.dp
}

/** Mise en page adaptative. */
public object PiscaLayout {
    public val marginCompact: Dp = 16.dp
    public val marginMedium: Dp = 24.dp
    public val marginExpanded: Dp = 24.dp
    public val marginLarge: Dp = 32.dp
    public val breakpointCompact: Dp = 0.dp
    public val breakpointMedium: Dp = 600.dp
    public val breakpointExpanded: Dp = 840.dp
    public val breakpointLarge: Dp = 1200.dp
    public val breakpointExtraLarge: Dp = 1600.dp
    public val touchTargetMin: Dp = 48.dp

    /** ENF-5.2 : 56 dp pour Nourri, Mort et l'appétit. */
    public val touchTargetCritical: Dp = 56.dp
    public val proseMaxWidth: Dp = 640.dp

    /** La largeur où un contenu passe sur deux colonnes. */
    public val columnsFrom: Dp = 520.dp

    /** La barre passe à gauche dès cette largeur de fenêtre... */
    public val sideBarFrom: Dp = 600.dp

    /** ... ou sous cette hauteur, si la fenêtre fait au moins [sideBarMinWidth] de large (ADR-017). */
    public val sideBarBelowHeight: Dp = 480.dp
    public val sideBarMinWidth: Dp = 480.dp
}
