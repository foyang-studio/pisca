package tech.foyang.pisca.feature.settings.appearance

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.model.ThemeMode
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.appearance_theme
import tech.foyang.pisca.feature.settings.resources.appearance_theme_dark
import tech.foyang.pisca.feature.settings.resources.appearance_theme_light
import tech.foyang.pisca.feature.settings.resources.appearance_theme_system
import tech.foyang.pisca.feature.settings.welcome.ChoiceRow

/** Le thème : comme le téléphone, clair ou sombre. */
@Composable
internal fun ThemeSection(
    selected: ThemeMode,
    highlighted: Boolean,
    onSelect: (ThemeMode) -> Unit,
) {
    AppearanceSection(stringResource(Res.string.appearance_theme), highlighted) {
        // Une liste de choix, pas des segments : « Comme le téléphone » tient à 200 %.
        Column(Modifier.selectableGroup()) {
            ThemeMode.entries.forEach { mode -> ChoiceRow(mode.label(), null, mode == selected, { onSelect(mode) }) }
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
