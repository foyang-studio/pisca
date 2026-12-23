package tech.foyang.pisca.feature.settings.appearance

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import tech.foyang.pisca.core.designsystem.components.settingHighlightColor
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * Une section de la rubrique, avec son titre. Mise en évidence, elle vient à l'écran et s'allume
 * (composants.md §9) ; sinon son fond reste transparent.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun AppearanceSection(
    title: String,
    highlighted: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(highlighted) { if (highlighted) requester.bringIntoView() }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .bringIntoViewRequester(requester)
                .background(settingHighlightColor(highlighted), MaterialTheme.shapes.large)
                .padding(PiscaSpacing.space3),
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        content()
    }
}
