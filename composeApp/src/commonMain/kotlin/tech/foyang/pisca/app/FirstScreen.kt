package tech.foyang.pisca.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import tech.foyang.pisca.core.designsystem.opening.OpeningTimeline
import tech.foyang.pisca.core.model.Route

/**
 * L'écran que l'ouverture va découvrir. Il se lit sous elle : Aujourd'hui sa ferme, l'accueil l'endroit où il avait été
 * laissé. Tant que ce n'est pas lu, l'ouverture reste, au lieu de découvrir un écran vide. Jamais plus de
 * [OpeningTimeline.FIRST_SCREEN_MAX] après son arrivée : une lecture en panne ne bloque pas l'app.
 */
@Stable
internal class FirstScreen {
    private var top by mutableStateOf<Route?>(null)
    private var read by mutableStateOf(false)
    private var waitedEnough by mutableStateOf(false)

    val ready: Boolean
        get() =
            when (top) {
                null -> false
                Route.Today, Route.Welcome -> read || waitedEnough
                else -> true
            }

    fun read() {
        read = true
    }

    suspend fun arrive(route: Route) {
        top = route
        delay(OpeningTimeline.FIRST_SCREEN_MAX)
        waitedEnough = true
    }
}

@Composable
internal fun rememberFirstScreen(top: Route?): FirstScreen {
    val first = remember { FirstScreen() }
    LaunchedEffect(top) { if (top != null) first.arrive(top) }
    return first
}
