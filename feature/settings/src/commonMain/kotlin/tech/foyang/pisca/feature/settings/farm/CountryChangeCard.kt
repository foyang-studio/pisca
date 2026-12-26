package tech.foyang.pisca.feature.settings.farm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.farm_country_becomes
import tech.foyang.pisca.feature.settings.resources.farm_country_cancel
import tech.foyang.pisca.feature.settings.resources.farm_country_change_text
import tech.foyang.pisca.feature.settings.resources.farm_country_change_title
import tech.foyang.pisca.feature.settings.resources.farm_country_confirm
import tech.foyang.pisca.feature.settings.resources.farm_country_currency
import tech.foyang.pisca.feature.settings.resources.farm_country_language
import tech.foyang.pisca.feature.settings.resources.farm_country_same
import tech.foyang.pisca.feature.settings.resources.farm_country_tax
import tech.foyang.pisca.feature.settings.resources.farm_country_time
import tech.foyang.pisca.feature.settings.resources.farm_language_en
import tech.foyang.pisca.feature.settings.resources.farm_language_fr
import tech.foyang.pisca.feature.settings.welcome.WelcomeActions
import tech.foyang.pisca.feature.settings.welcome.WelcomeUiState
import tech.foyang.pisca.feature.settings.welcome.title

/** Ce qu'un autre pays change, montré avant de l'accepter : la monnaie, la langue, la fiscalité et l'heure. */
@Composable
internal fun CountryChangeCard(
    state: WelcomeUiState,
    actions: WelcomeActions,
) {
    val from = state.selectedCountry ?: return
    val to = state.pendingCountry ?: return
    Card(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(PiscaSpacing.space4), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
            Text(
                stringResource(Res.string.farm_country_change_title, from.title(), to.title()),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(Res.string.farm_country_change_text), style = MaterialTheme.typography.bodyMedium)
            Change(Res.string.farm_country_currency, from.currencyCode, to.currencyCode)
            Change(Res.string.farm_country_language, language(from.defaultLanguage), language(to.defaultLanguage))
            Change(Res.string.farm_country_tax, from.taxRegime, to.taxRegime)
            Change(Res.string.farm_country_time, city(from.timeZone), city(to.timeZone))
            Button({ actions.answerCountry(accepted = true) }, Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetMin)) {
                Text(stringResource(Res.string.farm_country_confirm))
            }
            OutlinedButton(
                onClick = { actions.answerCountry(accepted = false) },
                modifier = Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetMin),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                border = BorderStroke(ButtonDefaults.outlinedButtonBorder().width, MaterialTheme.colorScheme.onSecondaryContainer),
            ) {
                Text(stringResource(Res.string.farm_country_cancel, from.title()))
            }
        }
    }
}

@Composable
private fun Change(
    label: StringResource,
    from: String,
    to: String,
) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(stringResource(label), style = MaterialTheme.typography.labelLarge)
        Text(
            if (from ==
                to
            ) {
                stringResource(Res.string.farm_country_same, from)
            } else {
                stringResource(Res.string.farm_country_becomes, from, to)
            },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** Le nom de la langue ; une langue sans traduction garde son code. */
@Composable
private fun language(code: String): String =
    when (code) {
        "fr" -> stringResource(Res.string.farm_language_fr)
        "en" -> stringResource(Res.string.farm_language_en)
        else -> code
    }

/** « Africa/Douala » → « Douala ». */
private fun city(timeZone: String): String = timeZone.substringAfterLast('/').replace('_', ' ')
