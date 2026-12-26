package tech.foyang.pisca.feature.settings.welcome

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import tech.foyang.pisca.core.designsystem.components.settingHighlightColor
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * La question où mène la recherche vient à l'écran et s'allume (CA-04.2). Le fond déborde un peu de la question :
 * elle ne bouge donc pas, qu'elle soit allumée ou non.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Modifier.settingHighlight(active: Boolean): Modifier {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(active) { if (active) requester.bringIntoView() }
    val color = settingHighlightColor(active)
    return fillMaxWidth().bringIntoViewRequester(requester).drawBehind {
        val outset = PiscaSpacing.space2.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(-outset, -outset),
            size = Size(size.width + outset * 2, size.height + outset * 2),
            cornerRadius = CornerRadius(PiscaSpacing.space4.toPx()),
        )
    }
}
