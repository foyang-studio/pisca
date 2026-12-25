package tech.foyang.pisca.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.PiscaStroke

/**
 * Une tâche à l'heure (composants.md §4) : colonne de l'heure, titre, détail, et l'action à droite
 * (le bouton Nourri, ou « Fait » pour l'eau). La ligne entière est la cible : [onClick] l'ouvre.
 *
 * @param detail « 2,2 kg de granulé 6 mm · 12 boîtes » : la boîte d'Audrey à côté des kg, jamais à la place.
 * @param spokenText « 8 heures, nourrir le bac A, 2,2 kilos de granulé 6 millimètres, 12 boîtes, à faire maintenant ».
 */
@Composable
public fun TaskRow(
    time: String,
    title: String,
    detail: String,
    state: TaskState,
    spokenText: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val now = state == TaskState.Now
    val accent = PiscaTheme.domain.attention.color
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = PiscaComponentTokens.TaskRow.minHeight)
                .height(IntrinsicSize.Min)
                .background(if (now) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .semantics(mergeDescendants = false) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(PiscaStroke.accent)
                .fillMaxHeight()
                .background(if (now) accent else Color.Transparent),
        )
        TaskRowBody(time, title, detail, state, spokenText, accent, Modifier.weight(1f))
        action?.let {
            Box(Modifier.padding(end = PiscaSpacing.space4)) { it() }
        }
    }
}

/** L'heure, le titre et le détail d'une tâche, lus d'un seul tenant par [spokenText]. */
@Composable
private fun TaskRowBody(
    time: String,
    title: String,
    detail: String,
    state: TaskState,
    spokenText: String,
    accent: Color,
    modifier: Modifier,
) {
    Row(
        modifier =
            modifier
                .alpha(if (state == TaskState.PastDone) PiscaComponentTokens.TaskRow.PAST_OPACITY else 1f)
                .padding(
                    start = PiscaSpacing.space3,
                    end = PiscaSpacing.space2,
                    top = PiscaSpacing.space3,
                    bottom = PiscaSpacing.space3,
                ).clearAndSetSemantics { contentDescription = spokenText },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
    ) {
        Text(
            time,
            style = PiscaTheme.numeric.clock,
            color = if (state == TaskState.Late) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = PiscaComponentTokens.TaskRow.timeWidth),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space0)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textDecoration = if (state == TaskState.Skipped) TextDecoration.LineThrough else null,
            )
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (state == TaskState.Late) {
            // En retard : l'horloge en latérite, pas la seule couleur de l'heure (ENF-5.6).
            Icon(PiscaIcons.Clock, contentDescription = null, tint = accent, modifier = Modifier.size(PiscaSpacing.space6))
        }
        if (state == TaskState.PastDone) {
            Icon(
                PiscaIcons.Check,
                contentDescription = null,
                tint = PiscaTheme.domain.success.color,
                modifier = Modifier.size(PiscaSpacing.space6),
            )
        }
    }
}
