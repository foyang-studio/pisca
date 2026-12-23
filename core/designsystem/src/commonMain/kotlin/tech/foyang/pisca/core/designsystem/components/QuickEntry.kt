package tech.foyang.pisca.core.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import kotlinx.coroutines.delay
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.shape.toShape
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaElevation
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * La saisie rapide au téléphone (composants.md §7) : un bouton de 80 dp qui s'étire en menu vers le haut,
 * six entrées de 56 dp en pilule, chacune icône et verbe. Le bouton devient × quand le menu est ouvert.
 *
 * L'état appartient à l'appelant : la coquille ferme aussi le menu au retour et sur un appui hors du menu
 * ([onExpandedChange] à faux). Échap le ferme au clavier. Sur grand écran, la saisie passe par la palette
 * de commandes (la recherche unique, composants.md §9).
 *
 * @param label « Saisie rapide » ; [collapsedState] « réduit » ; [expandedState] « développé, 6 options ».
 */
@Composable
public fun QuickEntry(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    items: List<QuickEntryItem>,
    label: String,
    collapsedState: String,
    expandedState: String,
    modifier: Modifier = Modifier,
) {
    val motion = PiscaTheme.motion
    Column(
        modifier =
            modifier.onKeyEvent { event ->
                val escape = expanded && event.type == KeyEventType.KeyUp && event.key == Key.Escape
                if (escape) onExpandedChange(false)
                escape
            },
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
    ) {
        items.forEachIndexed { index, item ->
            // Les entrées montent du bouton en cascade (M4) : la plus proche d'abord, puis les autres, chacune
            // `staggerMs` après la précédente. En mouvement réduit, le menu paraît en fondu, sans glissement.
            val order = items.lastIndex - index
            var shown by remember { mutableStateOf(expanded) }
            LaunchedEffect(expanded) {
                if (expanded) delay(motion.staggerDelayMillis(order))
                shown = expanded
            }
            val slide = !motion.reduced
            AnimatedVisibility(
                visible = shown && expanded,
                enter =
                    fadeIn(motion.fastEffects()) +
                        if (slide) slideInVertically(motion.fastSpatial()) { it * (order + 1) / 2 } else EnterTransition.None,
                exit =
                    fadeOut(motion.fastEffects()) +
                        if (slide) slideOutVertically(motion.fastSpatial()) { it * (order + 1) / 2 } else ExitTransition.None,
            ) {
                QuickEntryPill(item) {
                    onExpandedChange(false)
                    item.onClick()
                }
            }
        }
        QuickEntryButton(expanded, onExpandedChange, label, if (expanded) expandedState else collapsedState)
    }
}

/** Le bouton de 80 dp : + au repos, × menu ouvert ; ses coins passent de la forme du bouton à celle des entrées. */
@Composable
private fun QuickEntryButton(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    label: String,
    state: String,
) {
    val motion = PiscaTheme.motion
    val turn by animateFloatAsState(if (expanded) EIGHTH_TURN else 0f, motion.morph())
    val corner by animateDpAsState(
        if (expanded) {
            PiscaComponentTokens.QuickEntry.menuItemShape.cornerOr(PiscaComponentTokens.QuickEntry.fabSize)
        } else {
            PiscaComponentTokens.QuickEntry.shape.cornerOr(PiscaComponentTokens.QuickEntry.fabSize)
        },
        motion.morph(),
    )
    Surface(
        onClick = { onExpandedChange(!expanded) },
        shape =
            androidx.compose.foundation.shape
                .RoundedCornerShape(corner),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shadowElevation = PiscaElevation.level3,
        modifier =
            Modifier.size(PiscaComponentTokens.QuickEntry.fabSize).clearAndSetSemantics {
                contentDescription = label
                stateDescription = state
                role = Role.Button
                onClick {
                    onExpandedChange(!expanded)
                    true
                }
            },
    ) {
        Icon(
            PiscaIcons.Add,
            contentDescription = null,
            modifier = Modifier.padding(PiscaSpacing.space6).rotate(turn),
        )
    }
}

@Composable
private fun QuickEntryPill(
    item: QuickEntryItem,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = PiscaComponentTokens.QuickEntry.menuItemShape.toShape(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shadowElevation = PiscaElevation.level2,
        modifier = Modifier.heightIn(min = PiscaComponentTokens.QuickEntry.itemHeight),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = PiscaSpacing.space5, vertical = PiscaSpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
        ) {
            Icon(item.icon, contentDescription = null)
            Text(item.label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Le + tourne d'un huitième de tour et devient ×. */
private const val EIGHTH_TURN = 45f
