package tech.foyang.pisca.app

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.core.module.Module
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.opening.OpeningVersion
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.platform.SystemClocks
import tech.foyang.pisca.core.ui.opening.Opening
import tech.foyang.pisca.feature.today.TodayScreen

/** L'horloge du système, lue par `core:platform` (R7) : le reste de l'app la reçoit par Koin. */
public val systemClock: FarmClock = FarmClock { SystemClocks.now() }

/** Le journal de plantage de l'app, daté par l'horloge du système. */
public fun crashRecorder(
    directory: String,
    appVersion: String,
): CrashRecorder = CrashRecorder(directory, appVersion, systemClock)

/** Graphe Koin du spike : une seule liaison, l'horloge (R7). */
public fun appModule(): Module =
    module {
        single<FarmClock> { systemClock }
    }

/**
 * Assemblage : thème, injection, navigation typée (Navigation 3), et l'écran d'ouverture (ADR-004, second
 * étage) posé par-dessus le premier écran, qu'il découvre. L'écran ouvert est tenu à jour pour le journal de
 * plantage.
 *
 * Tant que la ferme n'est pas lue, l'ouverture est celle d'une première ouverture : version longue, nom de la
 * ferme vide, données prêtes d'emblée.
 */
@Composable
public fun App(
    platform: String,
    crashRecorder: CrashRecorder? = null,
) {
    KoinApplication(koinConfiguration { modules(appModule()) }) {
        PiscaTheme {
            val clock = koinInject<FarmClock>()
            val backStack = remember { mutableStateListOf<Route>(Route.Today) }
            val screen = backStack.lastOrNull()
            LaunchedEffect(screen) { crashRecorder?.screen = screen?.toString() }
            Box {
                NavDisplay(
                    backStack = backStack,
                    onBack = { backStack.removeLastOrNull() },
                    entryProvider = { route ->
                        when (route) {
                            Route.Today -> NavEntry(route) { TodayScreen("$platform · ${clock.now()}") }
                        }
                    },
                )
                Opening(
                    version = OpeningVersion.Long,
                    dataReady = true,
                    farmName = "",
                    versionName = BuildInfo.VERSION_NAME,
                    clock = SystemClocks::processUptimeMillis,
                )
            }
        }
    }
}
