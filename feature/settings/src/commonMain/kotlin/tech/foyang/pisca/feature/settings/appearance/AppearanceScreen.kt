package tech.foyang.pisca.feature.settings.appearance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.rememberDynamicPaletteSeed
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.appearance_title

/**
 * La rubrique Apparence (composants.md §12) : aperçu en direct, thème, couleurs, police, taille du
 * texte. Chaque choix s'applique aussitôt. [highlight] est le réglage où mène la recherche : l'écran y
 * défile et l'allume (CA-04.2).
 */
@Composable
public fun AppearanceScreen(
    viewModel: AppearanceViewModel,
    highlight: SettingKey?,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AppearanceContent(
        state = state,
        highlight = highlight,
        dynamicSeed = rememberDynamicPaletteSeed(),
        actions = remember(viewModel, onBack, onSearch, onHelp) { ViewModelAppearanceActions(viewModel, onBack, onSearch, onHelp) },
        modifier = modifier,
    )
}

/** L'écran sur un état donné ; `null` tant que le fichier n'est pas lu : seul l'en-tête s'affiche. */
@Composable
internal fun AppearanceContent(
    state: AppearanceUiState?,
    highlight: SettingKey?,
    dynamicSeed: Color?,
    actions: AppearanceActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(
            stringResource(Res.string.appearance_title),
            onBack = actions::back,
            onSearch = actions::search,
            onHelp = actions::help,
        )
        if (state != null) {
            Column(
                modifier =
                    Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space2)
                        .widthIn(max = PiscaLayout.proseMaxWidth),
                verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space4),
            ) {
                AppearancePreviewCard()
                ThemeSection(state.theme, highlight == SettingKey.Theme, actions::theme)
                PaletteSection(state.palette, dynamicSeed, highlight == SettingKey.Palette, actions::palette)
                TypePairingSection(state, highlight == SettingKey.TypePairing, actions::typePairing)
                TextSizeSection(state.textScalePercent, highlight == SettingKey.TextSize, actions::textScale)
            }
        }
    }
}
