package tech.foyang.pisca.core.designsystem.water

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.components.TaskState
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens.DayDrop as Tokens

/**
 * La journée en gouttes (composants.md §16, ADR-016) : une goutte par moment, dans l'ordre. L'état se lit à la forme et à l'icône
 * autant qu'à la couleur (ENF-5.6) : pleine et cochée, pleine à l'horloge, vide, ou barrée d'un trait.
 *
 * Les gouttes passent à la ligne quand la place manque : à 200 %, aucune heure n'est coupée ni collée à la suivante.
 */
@Composable
public fun DayDrops(
    drops: List<DayDrop>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
    ) {
        for (drop in drops) {
            Column(
                Modifier
                    .widthIn(min = Tokens.minWidth)
                    .padding(horizontal = PiscaSpacing.space1)
                    .clearAndSetSemantics { contentDescription = drop.spokenText },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1),
            ) {
                Drop(drop.state)
                Text(drop.time, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun Drop(state: TaskState) {
    val look = state.look()
    Box(
        Modifier.size(Tokens.size).drawWithCache {
            val outline = Tokens.outline.toPx()
            val path = dropPath(size.width, outline / 2)
            onDrawBehind {
                if (look.filled) drawPath(path, look.color) else drawPath(path, look.color, style = Stroke(outline))
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        look.icon?.let { Icon(it, contentDescription = null, tint = look.onColor, modifier = Modifier.size(Tokens.icon)) }
    }
}

private class DropLook(
    val color: Color,
    val onColor: Color,
    val filled: Boolean,
    val icon: ImageVector?,
)

@Composable
private fun TaskState.look(): DropLook {
    val domain = PiscaTheme.domain
    val scheme = MaterialTheme.colorScheme
    return when (this) {
        TaskState.PastDone -> DropLook(domain.success.color, domain.success.onColor, filled = true, PiscaIcons.Check)
        TaskState.Now -> DropLook(domain.attention.color, domain.attention.onColor, filled = true, PiscaIcons.Feed)
        TaskState.Late -> DropLook(domain.attention.color, domain.attention.onColor, filled = true, PiscaIcons.Clock)
        TaskState.Upcoming -> DropLook(scheme.outline, scheme.outline, filled = false, icon = null)
        TaskState.Skipped -> DropLook(scheme.outline, scheme.onSurfaceVariant, filled = false, PiscaIcons.Remove)
    }
}

/** Une goutte de [size] pixels, la pointe en haut, à [inset] du bord. */
private fun dropPath(
    size: Float,
    inset: Float,
): Path =
    Path().apply {
        val round = Rect(size * 0.12f + inset, size * 0.24f + inset, size * 0.88f - inset, size - inset)
        val middle = size / 2
        moveTo(middle, inset)
        cubicTo(middle + size * 0.1f, size * 0.2f, round.right, round.center.y - size * 0.16f, round.right, round.center.y)
        arcTo(round, 0f, 180f, false)
        cubicTo(round.left, round.center.y - size * 0.16f, middle - size * 0.1f, size * 0.2f, middle, inset)
        close()
    }
