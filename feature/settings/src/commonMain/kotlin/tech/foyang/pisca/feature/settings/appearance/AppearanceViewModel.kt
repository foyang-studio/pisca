package tech.foyang.pisca.feature.settings.appearance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.domain.settings.AppearanceStore
import tech.foyang.pisca.core.model.Appearance
import tech.foyang.pisca.core.model.ThemeMode

/**
 * La rubrique Apparence (composants.md §12). Chaque choix est enregistré aussitôt : l'app change sans
 * redémarrage (CA-01b.4). Un nom enregistré qui ne désigne plus une palette ou un accord livré revient
 * au défaut. [state] vaut `null` tant que le fichier n'est pas lu.
 */
public class AppearanceViewModel(
    private val store: AppearanceStore,
) : ViewModel() {
    public val state: StateFlow<AppearanceUiState?> =
        store.appearance
            .map { it.toUiState() }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    public fun selectTheme(theme: ThemeMode) {
        save { it.copy(theme = theme) }
    }

    public fun selectPalette(palette: PiscaPalette) {
        save { it.copy(palette = palette.name) }
    }

    public fun selectTypePairing(pairing: PiscaTypePairing) {
        save { it.copy(typePairing = pairing.name) }
    }

    /** La valeur est ramenée dans les bornes (85 à 130 %) : un curseur ne peut pas sortir de l'écran. */
    public fun setTextScale(percent: Int) {
        val bounded = percent.coerceIn(Appearance.TEXT_SCALE_RANGE.first, Appearance.TEXT_SCALE_RANGE.last)
        save { it.copy(textScalePercent = bounded) }
    }

    private fun save(change: (Appearance) -> Appearance) {
        viewModelScope.launch { store.update(change) }
    }
}

/**
 * L'apparence enregistrée, lue comme l'écran la montre. Une palette ou un accord inconnus (retirés
 * depuis) se lisent comme ceux par défaut. L'app y lit aussi le thème qu'elle applique.
 */
public fun Appearance.toUiState(): AppearanceUiState =
    AppearanceUiState(
        theme = theme,
        palette = PiscaPalette.entries.firstOrNull { it.name == palette } ?: PiscaPalette.Default,
        typePairing = PiscaTypePairing.entries.firstOrNull { it.name == typePairing } ?: PiscaTypePairing.Default,
        textScalePercent = textScalePercent,
    )
