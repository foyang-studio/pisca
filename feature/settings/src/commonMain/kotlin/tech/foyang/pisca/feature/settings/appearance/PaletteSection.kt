package tech.foyang.pisca.feature.settings.appearance

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PaletteSwatchGroup
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.appearance_colors
import tech.foyang.pisca.feature.settings.resources.appearance_dynamic_state
import tech.foyang.pisca.feature.settings.resources.appearance_dynamic_unavailable
import tech.foyang.pisca.feature.settings.resources.appearance_invariants
import tech.foyang.pisca.feature.settings.resources.appearance_palette_argile
import tech.foyang.pisca.feature.settings.resources.appearance_palette_basalte
import tech.foyang.pisca.feature.settings.resources.appearance_palette_dynamic
import tech.foyang.pisca.feature.settings.resources.appearance_palette_eau_profonde
import tech.foyang.pisca.feature.settings.resources.appearance_palette_lagune

/**
 * Les couleurs (US-01a) : les cinq pastilles. Un appui sur la Dynamique indisponible ne change rien :
 * la note sous le groupe en dit déjà la raison, toujours visible.
 */
@Composable
internal fun PaletteSection(
    selected: PiscaPalette,
    dynamicSeed: Color?,
    highlighted: Boolean,
    onSelect: (PiscaPalette) -> Unit,
) {
    val labels = PiscaPalette.entries.associateWith { stringResource(it.label()) }
    AppearanceSection(stringResource(Res.string.appearance_colors), highlighted) {
        PaletteSwatchGroup(
            selected = selected,
            onSelect = onSelect,
            label = { labels.getValue(it) },
            dynamicSeed = dynamicSeed,
            unavailableNote = stringResource(Res.string.appearance_dynamic_unavailable),
            unavailableState = stringResource(Res.string.appearance_dynamic_state),
            invariantsNote = stringResource(Res.string.appearance_invariants),
            onUnavailable = {},
        )
    }
}

private fun PiscaPalette.label() =
    when (this) {
        PiscaPalette.EauProfonde -> Res.string.appearance_palette_eau_profonde
        PiscaPalette.Lagune -> Res.string.appearance_palette_lagune
        PiscaPalette.Basalte -> Res.string.appearance_palette_basalte
        PiscaPalette.Argile -> Res.string.appearance_palette_argile
        PiscaPalette.Dynamic -> Res.string.appearance_palette_dynamic
    }
