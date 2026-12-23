package tech.foyang.pisca.feature.settings.appearance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.type.PiscaTextSizes
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.ui.money.formattedMoney
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.appearance_font
import tech.foyang.pisca.feature.settings.resources.appearance_font_sample
import tech.foyang.pisca.feature.settings.resources.appearance_pairing_chaleureux
import tech.foyang.pisca.feature.settings.resources.appearance_pairing_chaleureux_faces
import tech.foyang.pisca.feature.settings.resources.appearance_pairing_lisible
import tech.foyang.pisca.feature.settings.resources.appearance_pairing_lisible_faces
import tech.foyang.pisca.feature.settings.resources.appearance_pairing_net
import tech.foyang.pisca.feature.settings.resources.appearance_pairing_net_faces
import tech.foyang.pisca.feature.settings.resources.appearance_pairing_pisca
import tech.foyang.pisca.feature.settings.resources.appearance_pairing_pisca_faces

/**
 * La police (US-01b) : quatre cartes, deux par ligne, chacune écrite dans l'accord qu'elle propose
 * (composants.md §12). La carte choisie porte un anneau `primary` et un coin plus grand.
 */
@Composable
internal fun TypePairingSection(
    state: AppearanceUiState,
    highlighted: Boolean,
    onSelect: (PiscaTypePairing) -> Unit,
) {
    AppearanceSection(stringResource(Res.string.appearance_font), highlighted) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
            // Deux cartes par ligne ; une seule quand le texte, grossi, couperait leurs mots.
            val combined = LocalDensity.current.fontScale * state.textScalePercent
            val perRow = if (combined >= PiscaTextSizes.singleColumnPercent) 1 else PER_ROW
            PiscaTypePairing.entries.chunked(perRow).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
                    row.forEach { pairing ->
                        PairingCard(pairing, state, selected = pairing == state.typePairing, onSelect, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PairingCard(
    pairing: PiscaTypePairing,
    state: AppearanceUiState,
    selected: Boolean,
    onSelect: (PiscaTypePairing) -> Unit,
    modifier: Modifier,
) {
    val name = stringResource(pairing.names().first)
    val ring = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    // L'accord montré est celui de la carte, sur les couleurs et la taille courantes.
    PiscaTheme(
        palette = state.palette,
        typePairing = pairing,
        darkTheme = PiscaTheme.dark,
        textScale = state.textScalePercent / PERCENT,
    ) {
        OutlinedCard(
            modifier =
                modifier
                    .heightIn(min = PiscaComponentTokens.PaletteSwatch.minHeight)
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(pairing) }),
            shape = if (selected) MaterialTheme.shapes.extraLarge else MaterialTheme.shapes.medium,
            border = BorderStroke(PiscaComponentTokens.PaletteSwatch.ring, ring),
        ) {
            Column(Modifier.fillMaxWidth().padding(PiscaSpacing.space3), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
                Text(stringResource(Res.string.appearance_font_sample), style = MaterialTheme.typography.headlineMedium)
                Text(formattedMoney(Money(SAMPLE_AMOUNT, CurrencyCode.XAF)), style = PiscaTheme.numeric.moneySmall)
                Text(name, style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(pairing.names().second),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun PiscaTypePairing.names(): Pair<StringResource, StringResource> =
    when (this) {
        PiscaTypePairing.Pisca -> Res.string.appearance_pairing_pisca to Res.string.appearance_pairing_pisca_faces
        PiscaTypePairing.Lisible -> Res.string.appearance_pairing_lisible to Res.string.appearance_pairing_lisible_faces
        PiscaTypePairing.Net -> Res.string.appearance_pairing_net to Res.string.appearance_pairing_net_faces
        PiscaTypePairing.Chaleureux -> Res.string.appearance_pairing_chaleureux to Res.string.appearance_pairing_chaleureux_faces
    }

/** Deux cartes par ligne (composants.md §12). */
private const val PER_ROW = 2

/** « 1 240 F » : le montant que chaque carte écrit dans son accord. */
private const val SAMPLE_AMOUNT: Long = 1_240

private const val PERCENT = 100f
