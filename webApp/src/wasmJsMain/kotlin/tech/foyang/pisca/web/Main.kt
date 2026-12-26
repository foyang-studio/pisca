package tech.foyang.pisca.web

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.feature.today.TodayContent
import tech.foyang.pisca.feature.today.TodayUiState

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport {
        PiscaTheme { TodayContent(TodayUiState()) }
    }
}
