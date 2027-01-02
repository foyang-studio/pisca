package tech.foyang.pisca.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.ui.screen.LocalSideInset
import tech.foyang.pisca.core.ui.screen.WindowFold
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.TankPanes as Tokens

/** La liste des bacs, et la fiche [sheet] à sa droite quand il y en a une. Changer de bac ne change que la fiche. */
internal data class TankPanesScene(
    private val list: NavEntry<Route>,
    private val sheet: NavEntry<Route>?,
    private val fold: WindowFold?,
    override val previousEntries: List<NavEntry<Route>>,
) : Scene<Route> {
    override val key: Any = Destination.Tanks.name

    override val entries: List<NavEntry<Route>> = listOfNotNull(list, sheet)

    override val content: @Composable () -> Unit = {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val start = fold?.let { with(LocalDensity.current) { it.bounds.left.toDp() } } ?: listWidth(maxWidth, LocalSideInset.current)
            Row {
                Box(if (sheet == null && fold == null) Modifier.fillMaxWidth() else Modifier.width(start)) { list.Content() }
                if (fold != null) Spacer(Modifier.width(with(LocalDensity.current) { fold.bounds.width.toDp() }))
                if (sheet != null) {
                    // La barre est à gauche de la liste : la fiche a toute sa largeur.
                    CompositionLocalProvider(LocalSideInset provides PiscaSpacing.space0) {
                        Box(Modifier.weight(1f)) { key(sheet.contentKey) { sheet.Content() } }
                    }
                }
            }
        }
    }
}

private fun listWidth(
    width: Dp,
    bar: Dp,
): Dp = bar + ((width - bar) * Tokens.LIST_SHARE).coerceIn(Tokens.listMin, Tokens.listMax)

/** Met la liste et la fiche ensemble quand la fenêtre a la place ; les autres écrans gardent toute la place. */
internal fun tankPanesStrategy(panes: TankPanes): SceneStrategy<Route> =
    SceneStrategy { entries ->
        val at = entries.indexOfFirst { it.contentKey == listKey }
        val sheet = entries.last().takeIf { TANK_SHEET in it.metadata }
        // Bacs est à l'écran : la liste au-dessus de tout, ou une fiche.
        val shown = at >= 0 && (sheet != null || at == entries.lastIndex)
        if (!panes.beside || !shown) {
            null
        } else {
            // Rien entre les deux : le retour quitte la liste avec la fiche.
            val together = at >= entries.lastIndex - 1
            TankPanesScene(entries[at], sheet, panes.fold?.takeIf { it.vertical }, if (together) entries.take(at) else entries.dropLast(1))
        }
    }

/** Ce qui marque une fiche parmi les écrans ouverts. */
internal const val TANK_SHEET: String = "tank-sheet"

private val listKey = Destination.Tanks.entryKey(Route.Tanks)
