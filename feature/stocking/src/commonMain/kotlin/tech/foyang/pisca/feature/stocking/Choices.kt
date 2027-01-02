package tech.foyang.pisca.feature.stocking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/** Une réponse possible : ses mots, ce qu'elle veut dire, et ce qui se passe quand on la touche. */
internal class Choice(
    val title: String,
    val detail: String,
    val selected: Boolean,
    val onSelect: () -> Unit,
)

/**
 * Une question à une seule réponse, courte : deux réponses par ligne, et l'explication de celle qui est choisie, seule.
 * Un texte très grossi reprend une réponse par ligne. TalkBack les lit comme des boutons radio.
 */
@Composable
internal fun ChoiceQuestion(
    title: String,
    choices: List<Choice>,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Question(title, modifier) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
            if (PiscaTheme.enlarged) {
                choices.forEach { AnswerRow(it.title, it.detail, it.selected, it.onSelect) }
            } else {
                choices.chunked(2).forEach { pair ->
                    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
                        pair.forEach { ChoicePill(it, Modifier.weight(1f).fillMaxHeight()) }
                    }
                }
            }
        }
        if (!PiscaTheme.enlarged) choices.find { it.selected }?.let { QuietText(it.detail) }
        content()
    }
}

/** La réponse choisie se voit à sa couleur, à sa coche et à son contour : jamais à la couleur seule. */
@Composable
private fun ChoicePill(
    choice: Choice,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = choice.selected,
        onClick = choice.onSelect,
        modifier = modifier.semantics { role = Role.RadioButton },
        shape = MaterialTheme.shapes.large,
        color = if (choice.selected) colors.primaryContainer else colors.surface,
        contentColor = if (choice.selected) colors.onPrimaryContainer else colors.onSurface,
        border = if (choice.selected) null else BorderStroke(Dp.Hairline, colors.outline),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = PiscaLayout.touchTargetCritical)
                .padding(horizontal = PiscaSpacing.space3, vertical = PiscaSpacing.space2),
            horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (choice.selected) Icon(PiscaIcons.Check, contentDescription = null)
            Text(choice.title, style = MaterialTheme.typography.labelLarge)
        }
    }
}
