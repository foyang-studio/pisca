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
 * L'écran que l'ouverture va découvrir. Aujourd'hui se lit sous elle : tant que la ferme n'est pas lue, l'ouverture
 * reste, au lieu de découvrir un écran vide. Jamais plus de [OpeningTimeline.FIRST_SCREEN_MAX] après son
 * arrivée : une lecture en panne ne bloque pas l'app.
 */
@Stable
internal class FirstScreen {
    private var top by mutableStateOf<Route?>(null)
    private var todayRead by mutableStateOf(false)
    private var waitedEnough by mutableStateOf(false)

    val ready: Boolean get() = top != null && (top != Route.Today || todayRead || waitedEnough)

    fun read() {
        todayRead = true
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
