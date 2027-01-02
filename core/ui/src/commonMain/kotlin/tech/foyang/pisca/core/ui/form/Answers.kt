package tech.foyang.pisca.core.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.DialogProperties
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.form_leave_quit
import tech.foyang.pisca.core.ui.resources.form_leave_stay
import tech.foyang.pisca.core.ui.resources.form_leave_title
import tech.foyang.pisca.core.ui.screen.LocalWindowFold
import tech.foyang.pisca.core.ui.screen.clearOfFold

/** Une question et ses réponses. */
@Composable
public fun Question(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        content()
    }
}

/** Une réponse parmi d'autres : toute la ligne se touche, et TalkBack la lit comme un bouton radio. */
@Composable
public fun AnswerRow(
    title: String,
    detail: String,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = PiscaLayout.touchTargetMin)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
                .padding(vertical = PiscaSpacing.space1),
        horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
    ) {
        // Le rond suit la première ligne, même quand le texte grossi en prend plusieurs.
        val firstLine =
            with(LocalDensity.current) {
                MaterialTheme.typography.bodyLarge.lineHeight
                    .toDp()
            }
        Box(Modifier.height(firstLine), contentAlignment = Alignment.Center) { RadioButton(selected = selected, onClick = null) }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Deux champs courts côte à côte ; l'un sous l'autre quand le texte est très grossi. */
@Composable
public fun FieldPair(
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit,
) {
    if (PiscaTheme.enlarged) {
        Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
            first(Modifier.fillMaxWidth())
            second(Modifier.fillMaxWidth())
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
            first(Modifier.weight(1f))
            second(Modifier.weight(1f))
        }
    }
}

@Composable
public fun ErrorText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
}

@Composable
public fun QuietText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Le bouton qui termine un formulaire. */
@Composable
public fun BigButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Button(onClick, Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetCritical), enabled = enabled) { Text(label) }
}

/** Une réponse de l'app à la place du formulaire : lecture ratée, bac disparu, lot enregistré. */
@Composable
public fun FormMessage(
    title: String,
    detail: String?,
    action: String,
    onAction: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    Column(
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        if (detail != null) QuietText(detail)
    }
    content()
    BigButton(action, onAction)
}

/** Ce qui ferme l'écran perdrait une saisie ; [lost] dit laquelle. */
@Composable
public fun LeaveDialog(
    lost: String,
    navigation: FormNavigation,
) {
    AlertDialog(
        onDismissRequest = navigation::stay,
        modifier = Modifier.clearOfFold(),
        title = { Text(stringResource(Res.string.form_leave_title)) },
        text = { Text(lost) },
        confirmButton = { TextButton(navigation::stay) { Text(stringResource(Res.string.form_leave_stay)) } },
        dismissButton = { TextButton(navigation::quit) { Text(stringResource(Res.string.form_leave_quit)) } },
        // La largeur d'Android centrerait la question, sous la pliure d'un appareil à moitié ouvert.
        properties = DialogProperties(usePlatformDefaultWidth = LocalWindowFold.current == null),
    )
}
