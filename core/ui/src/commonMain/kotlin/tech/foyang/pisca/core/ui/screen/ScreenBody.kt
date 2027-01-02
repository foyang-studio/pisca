package tech.foyang.pisca.core.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * Le corps d'un écran de réglages ou de lecture, sous son en-tête : il défile, à côté de la barre, et ne s'étire jamais au-delà
 * de ce qui se lit bien (640 dp). [contentPadding] est la place que la barre du bas cache.
 */
@Composable
public fun ScreenBody(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .besideBar()
                .padding(horizontal = PiscaLayout.marginCompact, vertical = PiscaSpacing.space4)
                .widthIn(max = PiscaLayout.proseMaxWidth),
        verticalArrangement = verticalArrangement,
        content = content,
    )
}
