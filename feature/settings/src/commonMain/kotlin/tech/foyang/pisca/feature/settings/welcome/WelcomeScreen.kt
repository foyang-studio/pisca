package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.CountryChoice
import tech.foyang.pisca.core.domain.welcome.SpeciesChoice
import tech.foyang.pisca.core.domain.welcome.WelcomeProblem
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.welcome_box
import tech.foyang.pisca.feature.settings.resources.welcome_box_grams
import tech.foyang.pisca.feature.settings.resources.welcome_box_optional
import tech.foyang.pisca.feature.settings.resources.welcome_box_use
import tech.foyang.pisca.feature.settings.resources.welcome_country
import tech.foyang.pisca.feature.settings.resources.welcome_country_cm
import tech.foyang.pisca.feature.settings.resources.welcome_country_cm_detail
import tech.foyang.pisca.feature.settings.resources.welcome_cycle
import tech.foyang.pisca.feature.settings.resources.welcome_cycle_no
import tech.foyang.pisca.feature.settings.resources.welcome_cycle_yes
import tech.foyang.pisca.feature.settings.resources.welcome_farm_name_help
import tech.foyang.pisca.feature.settings.resources.welcome_farm_name_label
import tech.foyang.pisca.feature.settings.resources.welcome_farm_name_optional
import tech.foyang.pisca.feature.settings.resources.welcome_farm_name_too_long
import tech.foyang.pisca.feature.settings.resources.welcome_intro
import tech.foyang.pisca.feature.settings.resources.welcome_problem_box
import tech.foyang.pisca.feature.settings.resources.welcome_problems
import tech.foyang.pisca.feature.settings.resources.welcome_save_failed
import tech.foyang.pisca.feature.settings.resources.welcome_save_retry
import tech.foyang.pisca.feature.settings.resources.welcome_saving
import tech.foyang.pisca.feature.settings.resources.welcome_species
import tech.foyang.pisca.feature.settings.resources.welcome_species_provisional
import tech.foyang.pisca.feature.settings.resources.welcome_submit
import tech.foyang.pisca.feature.settings.resources.welcome_tank_add
import tech.foyang.pisca.feature.settings.resources.welcome_tank_default_name
import tech.foyang.pisca.feature.settings.resources.welcome_tanks
import tech.foyang.pisca.feature.settings.resources.welcome_tanks_none
import tech.foyang.pisca.feature.settings.resources.welcome_title

/**
 * L'accueil de configuration E1 (US-01 à US-03) : le nom facultatif, le pays, l'espèce, le cycle, les
 * bacs et la boîte de mesure. Tout fonctionne sans réseau (CA-01.3). Une fois la ferme créée, la porte
 * de l'app ouvre Aujourd'hui d'elle-même : l'écran n'a pas à naviguer.
 */
@Composable
public fun WelcomeScreen(
    viewModel: WelcomeViewModel,
    onSearch: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WelcomeContent(
        state = state,
        actions = remember(viewModel, onSearch, onHelp) { ViewModelWelcomeActions(viewModel, onSearch, onHelp) },
        modifier = modifier,
    )
}

@Composable
internal fun WelcomeContent(
    state: WelcomeUiState,
    actions: WelcomeActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(stringResource(Res.string.welcome_title), onSearch = actions::search, onHelp = actions::help)
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space2)
                    .widthIn(max = PiscaLayout.proseMaxWidth),
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6),
        ) {
            Text(stringResource(Res.string.welcome_intro), style = MaterialTheme.typography.bodyLarge)
            FarmName(state, actions::farmName)
            Question(Res.string.welcome_country) {
                state.countries.forEach { country ->
                    ChoiceRow(country.title(), country.detail(), country.code == state.countryCode, { actions.country(country.code) })
                }
            }
            Question(Res.string.welcome_species) {
                state.species.forEach { species ->
                    ChoiceRow(
                        title = species.displayName(),
                        detail = if (species.provisional) stringResource(Res.string.welcome_species_provisional) else null,
                        selected = species.id == state.speciesId,
                        onSelect = { actions.species(species.id) },
                    )
                }
            }
            Question(Res.string.welcome_cycle) {
                listOf(false, true).forEach { started ->
                    ChoiceRow(
                        title = stringResource(if (started) Res.string.welcome_cycle_yes else Res.string.welcome_cycle_no),
                        detail = null,
                        selected = state.cycleStarted == started,
                        onSelect = { actions.cycleStarted(started) },
                    )
                }
            }
            Tanks(state, actions)
            MeasuringBox(state, actions::measuringBox)
            Footer(state, actions::submit)
        }
    }
}

@Composable
private fun FarmName(
    state: WelcomeUiState,
    onChange: (String) -> Unit,
) {
    val tooLong = WelcomeProblem.FarmNameTooLong in state.problems
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
        OutlinedTextField(
            value = state.farmName,
            onValueChange = onChange,
            label = { Text(stringResource(Res.string.welcome_farm_name_label)) },
            supportingText = {
                Text(
                    if (tooLong) {
                        stringResource(Res.string.welcome_farm_name_too_long, state.farmNameMaxLength)
                    } else {
                        stringResource(Res.string.welcome_farm_name_optional)
                    },
                )
            },
            isError = tooLong,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(Res.string.welcome_farm_name_help),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Tanks(
    state: WelcomeUiState,
    actions: WelcomeActions,
) {
    val problems = state.problems.filterIsInstance<WelcomeProblem.Tank>().associate { it.index to it.problems }
    val defaultName = stringResource(Res.string.welcome_tank_default_name, state.tanks.size + 1)
    Question(Res.string.welcome_tanks) {
        state.tanks.forEachIndexed { index, tank ->
            TankCard(
                tank = tank,
                problems = problems[index].orEmpty(),
                onChange = { actions.changeTank(index, it) },
                onRemove = { actions.removeTank(index) },
            )
        }
        if (state.tanks.isEmpty()) {
            Text(
                stringResource(Res.string.welcome_tanks_none),
                style = MaterialTheme.typography.bodyMedium,
                color =
                    if (WelcomeProblem.NoTank in
                        state.problems
                    ) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
        }
        OutlinedButton(
            onClick = { actions.addTank(newTank(defaultName)) },
            modifier = Modifier.heightIn(min = PiscaLayout.touchTargetMin),
        ) {
            Icon(PiscaIcons.Add, contentDescription = null)
            Text(stringResource(Res.string.welcome_tank_add), modifier = Modifier.padding(start = PiscaSpacing.space2))
        }
    }
}

@Composable
private fun MeasuringBox(
    state: WelcomeUiState,
    onChange: (Int?) -> Unit,
) {
    val grams = state.measuringBoxGrams
    Question(Res.string.welcome_box) {
        Text(
            stringResource(Res.string.welcome_box_optional),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetMin)) {
            Text(stringResource(Res.string.welcome_box_use), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Switch(checked = grams != null, onCheckedChange = { onChange(if (it) 0 else null) })
        }
        if (grams != null) {
            val wrong = WelcomeProblem.MeasuringBoxNotPositive in state.problems
            NumberField(grams, { onChange(it) }, stringResource(Res.string.welcome_box_grams), wrong, Modifier.fillMaxWidth())
            if (wrong) {
                Text(
                    stringResource(Res.string.welcome_problem_box),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun Footer(
    state: WelcomeUiState,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
    ) {
        if (state.saveFailed) {
            Text(
                stringResource(Res.string.welcome_save_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        } else if (state.problems.isNotEmpty()) {
            Text(
                stringResource(Res.string.welcome_problems),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Button(
            onClick = onSubmit,
            enabled = state.loaded && !state.saving,
            modifier = Modifier.fillMaxWidth().heightIn(min = PiscaLayout.touchTargetCritical),
        ) {
            Text(
                stringResource(
                    when {
                        state.saving -> Res.string.welcome_saving
                        state.saveFailed -> Res.string.welcome_save_retry
                        else -> Res.string.welcome_submit
                    },
                ),
            )
        }
    }
}

@Composable
private fun Question(
    title: StringResource,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        content()
    }
}

/** Un bac neuf : une bâche rectangulaire à mesurer, repas à satiété (le défaut du pack). */
private fun newTank(name: String): TankDraft = TankDraft(name = name, type = TankType.Tarp, shape = TankShape.Rectangular(0, 0, 0))

/** Le nom du pays dans la langue de l'app ; un pays sans traduction garde son code. */
@Composable
private fun CountryChoice.title(): String = if (code == CAMEROON) stringResource(Res.string.welcome_country_cm) else code

@Composable
private fun CountryChoice.detail(): String? = if (code == CAMEROON) stringResource(Res.string.welcome_country_cm_detail) else null

/** Le nom français de l'espèce, puis l'anglais, puis le latin, puis son identifiant. */
private fun SpeciesChoice.displayName(): String = names["fr"] ?: names["en"] ?: names["latin"] ?: id

private const val CAMEROON = "CM"
