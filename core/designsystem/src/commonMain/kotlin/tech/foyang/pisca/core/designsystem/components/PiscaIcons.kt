package tech.foyang.pisca.core.designsystem.components

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import tech.foyang.pisca.core.designsystem.color.IconInk
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * Les icônes de Pisca, dessinées sur une grille de 24 : trait de 2, bouts arrondis. Elles sont teintées
 * par `Icon` ; la couleur ne porte jamais seule l'information, l'icône est toujours accompagnée d'un mot.
 */
public object PiscaIcons {
    public val Check: ImageVector by lazy { stroked("Check", "M5 12.5l4.5 4.5L19 7.5") }
    public val Add: ImageVector by lazy { stroked("Add", "M12 5v14M5 12h14") }
    public val Close: ImageVector by lazy { stroked("Close", "M6 6l12 12M18 6L6 18") }
    public val ArrowUp: ImageVector by lazy { stroked("ArrowUp", "M12 19V5M6 11l6-6 6 6") }
    public val ArrowDown: ImageVector by lazy { stroked("ArrowDown", "M12 5v14M6 13l6 6 6-6") }
    public val ExpandMore: ImageVector by lazy { stroked("ExpandMore", "M6 9l6 6 6-6") }
    public val Remove: ImageVector by lazy { stroked("Remove", "M5 12h14") }
    public val Search: ImageVector by lazy { stroked("Search", "M10.5 3.5a7 7 0 1 0 0 14a7 7 0 1 0 0-14zM15.5 15.5L20.5 20.5") }
    public val Help: ImageVector by lazy {
        stroked("Help", "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18zM9.5 9.5a2.5 2.5 0 1 1 3.4 2.3c-.6.3-.9.8-.9 1.4V14M12 17v.01")
    }

    public val Back: ImageVector by lazy { stroked("Back", "M19 12H5M11 6l-6 6 6 6") }
    public val ChevronRight: ImageVector by lazy { stroked("ChevronRight", "M9 6l6 6-6 6") }

    /** Conseil `info` : l'ampoule. */
    public val Lightbulb: ImageVector by lazy {
        stroked("Lightbulb", "M9 21h6M9.5 17.5h5M12 3a6 6 0 0 0-3.5 10.9V16h7v-2.1A6 6 0 0 0 12 3z")
    }

    /** Conseil `opportunity` : la pièce. */
    public val Coin: ImageVector by lazy {
        stroked(
            "Coin",
            "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18zM14.5 9h-3.25a1.75 1.75 0 0 0 0 3.5h1.5a1.75 1.75 0 0 1 0 3.5H9.5M12 7v2M12 16v1.5",
        )
    }

    /** Conseil `attention` : l'horloge. */
    public val Contrast: ImageVector by lazy {
        stroked(
            "Contrast",
            "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18zM12 3v18M12 8l6 -1M12 12h9M12 16l6 1",
        )
    }
    public val Clock: ImageVector by lazy { stroked("Clock", "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18zM12 7.5V12l3 2") }

    /** Conseil `risk`, perte : le triangle. */
    public val Warning: ImageVector by lazy { stroked("Warning", "M12 3.5L2.5 20h19zM12 10v4M12 17v.01") }

    /** Destination « Bacs » : un bac et son eau. */
    public val Tank: ImageVector by lazy { stroked("Tank", "M4 6v9a5 5 0 0 0 5 5h6a5 5 0 0 0 5-5V6M4 11c3-2 5 2 8 0s5 2 8 0") }

    /** Destination « Ma ferme » : la maison. */
    public val Farm: ImageVector by lazy { stroked("Farm", "M4 11l8-7 8 7v8a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1zM10 20v-6h4v6") }

    /** Saisie « Nourri » : le bol de granulés. */
    public val Feed: ImageVector by lazy { stroked("Feed", "M3.5 12h17a8.5 8.5 0 0 1-17 0zM8 8.5v.01M12 7v.01M16 8.5v.01") }

    /** Saisie « Mort » : le poisson barré. */
    public val Mortality: ImageVector by lazy { stroked("Mortality", "M3 12c3-4 8-5.5 12-3l5-3v12l-5-3c-4 2.5-9 1-12-3zM4 20L20 4") }

    /** Saisie « Vente » : l'étiquette. */
    public val Sale: ImageVector by lazy { stroked("Sale", "M3.5 12.5V4.5a1 1 0 0 1 1-1h8l8 8-9 9zM8 8v.01") }

    /** Saisie « Dépense » : le portefeuille qui se vide. */
    public val Expense: ImageVector by lazy { stroked("Expense", "M4 7h14v12H4zM4 7l10-3.5V7M14 13h7M18.5 10.5L21 13l-2.5 2.5") }

    /** Saisie « Pesée » : la balance. */
    public val Weigh: ImageVector by lazy { stroked("Weigh", "M5.5 20h13l-2-11h-9zM12 4v5M9.5 4h5") }

    /** Saisie « Eau » : la goutte. */
    public val Water: ImageVector by lazy { stroked("Water", "M12 3c-3.5 4.5-6.5 8-6.5 11.5a6.5 6.5 0 0 0 13 0C18.5 11 15.5 7.5 12 3z") }

    private fun stroked(
        name: String,
        path: String,
    ): ImageVector =
        ImageVector
            .Builder(
                name = name,
                defaultWidth = PiscaSpacing.space6,
                defaultHeight = PiscaSpacing.space6,
                viewportWidth = GRID,
                viewportHeight = GRID,
            ).addPath(
                pathData = addPathNodes(path),
                stroke = SolidColor(IconInk),
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ).build()

    private const val GRID = 24f
    private const val STROKE = 2f
}
