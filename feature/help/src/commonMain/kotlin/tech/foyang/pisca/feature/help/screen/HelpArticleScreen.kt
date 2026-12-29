package tech.foyang.pisca.feature.help.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.components.PiscaIcons
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.core.model.route
import tech.foyang.pisca.core.ui.screen.ListRow
import tech.foyang.pisca.core.ui.screen.RowGroup
import tech.foyang.pisca.core.ui.screen.ScreenHeader
import tech.foyang.pisca.feature.help.HelpArticle
import tech.foyang.pisca.feature.help.HelpArticles
import tech.foyang.pisca.feature.help.resources.Res
import tech.foyang.pisca.feature.help.resources.help_article_see_also
import tech.foyang.pisca.feature.help.resources.help_article_settings
import tech.foyang.pisca.feature.help.resources.help_article_step_spoken
import tech.foyang.pisca.feature.help.resources.help_article_steps
import tech.foyang.pisca.feature.help.resources.help_article_tip
import tech.foyang.pisca.feature.help.resources.help_screen_title
import tech.foyang.pisca.feature.help.resources.help_setting_country
import tech.foyang.pisca.feature.help.resources.help_setting_cycle
import tech.foyang.pisca.feature.help.resources.help_setting_farm_name
import tech.foyang.pisca.feature.help.resources.help_setting_measuring_box
import tech.foyang.pisca.feature.help.resources.help_setting_palette
import tech.foyang.pisca.feature.help.resources.help_setting_species
import tech.foyang.pisca.feature.help.resources.help_setting_tanks
import tech.foyang.pisca.feature.help.resources.help_setting_text_size
import tech.foyang.pisca.feature.help.resources.help_setting_theme
import tech.foyang.pisca.feature.help.resources.help_setting_type_pairing

/**
 * Un article d'aide, toujours dans le même ordre (composants.md §11) : rubrique, titre, en bref, pas à
 * pas, bon à savoir, réglages liés (qui s'ouvrent mis en évidence), voir aussi. Le retour revient à
 * l'écran d'origine ; « Toute l'aide » ouvre la rubrique.
 */
@Composable
public fun HelpArticleScreen(
    article: HelpArticle,
    onOpen: (Route) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        ScreenHeader(
            stringResource(Res.string.help_screen_title),
            onBack = onBack,
            onSearch = { onOpen(Route.Search) },
            onHelp = { onOpen(Route.Help) },
        )
        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space4)
                    .widthIn(max = PiscaLayout.proseMaxWidth),
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space4),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
                Text(
                    stringResource(article.topic.title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(article.title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() },
                )
            }
            Text(stringResource(article.brief), style = MaterialTheme.typography.bodyLarge)
            Steps(article)
            article.tip?.let { Tip(stringResource(it)) }
            if (article.settings.isNotEmpty()) {
                Section(stringResource(Res.string.help_article_settings)) {
                    RowGroup {
                        article.settings.forEach { key ->
                            ListRow(title = key.label(), detail = null, onClick = { onOpen(key.route()) })
                        }
                    }
                }
            }
            val related = article.seeAlso.mapNotNull(HelpArticles::article)
            if (related.isNotEmpty()) {
                Section(stringResource(Res.string.help_article_see_also)) {
                    RowGroup {
                        related.forEach { other ->
                            ListRow(title = stringResource(other.title), detail = null, onClick = { onOpen(Route.HelpArticle(other.id)) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Steps(article: HelpArticle) {
    Section(stringResource(Res.string.help_article_steps)) {
        article.steps.forEachIndexed { index, step ->
            val text = stringResource(step)
            val spoken = stringResource(Res.string.help_article_step_spoken, index + 1, text)
            Row(
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = spoken },
                horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
            ) {
                // Chiffres tabulaires : le texte de chaque étape commence au même endroit.
                Text(
                    (index + 1).toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = TABULAR),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Tip(text: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Row(Modifier.padding(PiscaSpacing.space4), horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
            Icon(PiscaIcons.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
                Text(
                    stringResource(Res.string.help_article_tip),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    }
}

@Composable
private fun Section(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        content()
    }
}

@Composable
private fun SettingKey.label(): String =
    stringResource(
        when (this) {
            SettingKey.Theme -> Res.string.help_setting_theme
            SettingKey.Palette -> Res.string.help_setting_palette
            SettingKey.TypePairing -> Res.string.help_setting_type_pairing
            SettingKey.TextSize -> Res.string.help_setting_text_size
            SettingKey.FarmName -> Res.string.help_setting_farm_name
            SettingKey.Country -> Res.string.help_setting_country
            SettingKey.Species -> Res.string.help_setting_species
            SettingKey.Cycle -> Res.string.help_setting_cycle
            SettingKey.Tanks -> Res.string.help_setting_tanks
            SettingKey.MeasuringBox -> Res.string.help_setting_measuring_box
        },
    )

/** Les chiffres de même largeur de la police (OpenType `tnum`). */
private const val TABULAR = "tnum"
