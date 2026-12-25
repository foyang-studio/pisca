package tech.foyang.pisca.core.designsystem.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.motion.PiscaMotion
import tech.foyang.pisca.core.designsystem.shape.toShape
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.PiscaStroke

/**
 * La carte du conseiller (composants.md §5) : chaque conseil chiffre sa décision en FCFA et cite sa source.
 *
 * Barre d'accent de la couleur du niveau, icône et mot du niveau, titre-verdict, le chiffre ([figure],
 * un `MoneyText` de `core:ui`), le raisonnement sur deux lignes (dépliable), une action principale et
 * « Pas pertinent ». Fond `surfaceContainerHigh`, jamais un conteneur coloré plein.
 *
 * TalkBack lit le titre, le chiffre, le niveau, puis les actions ; le raisonnement replié s'annonce par
 * [moreLabel] (« plus de détails »). Le pied cite la règle et la donnée (« Règle R2 · stock du 9 déc. »).
 */
@Composable
public fun AdvisorCard(
    level: AdvisorLevel,
    levelLabel: String,
    title: String,
    figure: @Composable () -> Unit,
    reasoning: String,
    source: String,
    moreLabel: String,
    actionLabel: String,
    onAction: () -> Unit,
    dismissLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    // Le dépliage n'est offert que si le raisonnement dépasse ses deux lignes.
    var overflows by remember(reasoning) { mutableStateOf(false) }
    val accent = level.accent()
    val motion = PiscaTheme.motion
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PiscaComponentTokens.AdvisorCard.shape.toShape(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(PiscaStroke.accent).fillMaxHeight().background(accent))
            Column(
                Modifier.weight(1f).padding(PiscaComponentTokens.AdvisorCard.padding),
                verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                figure()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
                    Icon(level.icon(), contentDescription = null, tint = accent, modifier = Modifier.size(PiscaSpacing.space5))
                    Text(levelLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(Modifier.animateContentSize(motion.defaultSpatial())) {
                    Text(
                        reasoning,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (expanded) Int.MAX_VALUE else REASONING_LINES,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow },
                    )
                    if (overflows || expanded) MoreButton(expanded, { expanded = it }, moreLabel, motion)
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
                    verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(onClick = onAction) { Text(actionLabel) }
                    TextButton(onClick = onDismiss) { Text(dismissLabel) }
                }
                // ENF-8 : aucun conseil sans sa source, toujours visible.
                Text(source, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AdvisorLevel.accent(): Color =
    when (this) {
        AdvisorLevel.Info -> PiscaTheme.domain.water.color
        AdvisorLevel.Opportunity -> PiscaTheme.domain.money.color
        AdvisorLevel.Attention -> PiscaTheme.domain.attention.color
        AdvisorLevel.Risk -> MaterialTheme.colorScheme.error
    }

private fun AdvisorLevel.icon(): ImageVector =
    when (this) {
        AdvisorLevel.Info -> PiscaIcons.Lightbulb
        AdvisorLevel.Opportunity -> PiscaIcons.Coin
        AdvisorLevel.Attention -> PiscaIcons.Clock
        AdvisorLevel.Risk -> PiscaIcons.Warning
    }

private const val REASONING_LINES = 2
private const val HALF_TURN = 180f

/** Le bouton qui déplie le raisonnement ; il dit son état (actions Expand / Collapse). */
@Composable
private fun MoreButton(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    label: String,
    motion: PiscaMotion,
) {
    val turn by animateFloatAsState(if (expanded) HALF_TURN else 0f, motion.fastSpatial())
    TextButton(
        onClick = { onExpandedChange(!expanded) },
        modifier =
            Modifier.semantics {
                if (expanded) {
                    collapse {
                        onExpandedChange(false)
                        true
                    }
                } else {
                    expand {
                        onExpandedChange(true)
                        true
                    }
                }
            },
    ) {
        Text(label)
        Icon(PiscaIcons.ExpandMore, contentDescription = null, modifier = Modifier.rotate(turn))
    }
}
