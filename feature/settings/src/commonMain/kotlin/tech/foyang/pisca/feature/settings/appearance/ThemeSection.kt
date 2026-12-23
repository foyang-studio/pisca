package tech.foyang.pisca.feature.settings.appearance

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.model.ThemeMode
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.appearance_theme
import tech.foyang.pisca.feature.settings.resources.appearance_theme_dark
import tech.foyang.pisca.feature.settings.resources.appearance_theme_light
import tech.foyang.pisca.feature.settings.resources.appearance_theme_system

/** Le thème : comme le téléphone, clair ou sombre. */
@Composable
internal fun ThemeSection(
    selected: ThemeMode,
    highlighted: Boolean,
    onSelect: (ThemeMode) -> Unit,
) {
    AppearanceSection(stringResource(Res.string.appearance_theme), highlighted) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = mode == selected,
                    onClick = { onSelect(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                ) { Text(mode.label()) }
            }
        }
    }
}

@Composable
private fun ThemeMode.label(): String =
    stringResource(
        when (this) {
            ThemeMode.System -> Res.string.appearance_theme_system
            ThemeMode.Light -> Res.string.appearance_theme_light
            ThemeMode.Dark -> Res.string.appearance_theme_dark
        },
    )
