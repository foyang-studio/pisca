package tech.foyang.pisca.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.dsl.koinConfiguration
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.opening.OpeningVersion
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.domain.farm.ReadFarmName
import tech.foyang.pisca.core.domain.search.SearchContributor
import tech.foyang.pisca.core.domain.settings.AppearanceStore
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.ResolveStart
import tech.foyang.pisca.core.domain.welcome.StartDestination
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.model.Appearance
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.ThemeMode
import tech.foyang.pisca.core.platform.SystemClocks
import tech.foyang.pisca.core.ui.opening.Opening
import tech.foyang.pisca.feature.help.HelpArticles
import tech.foyang.pisca.feature.help.screen.HelpArticleScreen
import tech.foyang.pisca.feature.help.screen.HelpScreen
import tech.foyang.pisca.feature.help.search.SearchScreen
import tech.foyang.pisca.feature.help.search.SearchViewModel
import tech.foyang.pisca.feature.settings.appearance.AppearanceScreen
import tech.foyang.pisca.feature.settings.appearance.AppearanceViewModel
import tech.foyang.pisca.feature.settings.appearance.toUiState
import tech.foyang.pisca.feature.settings.welcome.WelcomeScreen
import tech.foyang.pisca.feature.settings.welcome.WelcomeViewModel
import tech.foyang.pisca.feature.today.TodayScreen

/** L'horloge du système, lue par `core:platform` (R7) : le reste de l'app la reçoit par Koin. */
public val systemClock: FarmClock = FarmClock { SystemClocks.now() }

/** Le journal de plantage de l'app, daté par l'horloge du système. */
public fun crashRecorder(
    directory: String,
    appVersion: String,
): CrashRecorder = CrashRecorder(directory, appVersion, systemClock)

/**
 * Assemblage : injection, thème de l'apparence enregistrée, navigation typée (Navigation 3), et l'écran
 * d'ouverture (ADR-004, second étage) posé par-dessus le premier écran, qu'il découvre.
 *
 * La porte ([ResolveStart]) choisit le premier écran : l'accueil tant qu'il n'y a ni ferme ni bac,
 * Aujourd'hui ensuite. Pendant la lecture du stockage, l'ouverture attend, sans dévoiler. L'écran ouvert
 * est tenu à jour pour le journal de plantage.
 */
@Composable
public fun App(
    platform: String,
    storage: AppStorage,
    crashRecorder: CrashRecorder? = null,
) {
    KoinApplication(koinConfiguration { modules(appModule(storage)) }) {
        val appearance by koinInject<AppearanceStore>().appearance.collectAsStateWithLifecycle(null)
        val look = appearance?.toUiState()
        PiscaTheme(
            palette = look?.palette ?: PiscaPalette.Default,
            typePairing = look?.typePairing ?: PiscaTypePairing.Default,
            darkTheme =
                when (look?.theme) {
                    ThemeMode.Light -> false
                    ThemeMode.Dark -> true
                    ThemeMode.System, null -> isSystemInDarkTheme()
                },
            textScale = (look?.textScalePercent ?: Appearance.DEFAULT_TEXT_SCALE_PERCENT) / PERCENT,
        ) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                AppContent(platform, crashRecorder)
            }
        }
    }
}

@Composable
private fun AppContent(
    platform: String,
    crashRecorder: CrashRecorder?,
) {
    val destination by koinInject<ResolveStart>().destination.collectAsStateWithLifecycle(StartDestination.Loading)
    val readFarmName = koinInject<ReadFarmName>()
    val farmName by produceState("", destination) { value = readFarmName().orEmpty() }
    val backStack = remember { mutableStateListOf<Route>() }
    LaunchedEffect(destination) { backStack.resetTo(destination.root()) }
    val screen = backStack.lastOrNull()
    LaunchedEffect(screen) { crashRecorder?.screen = screen?.toString() }
    Box {
        if (backStack.isNotEmpty()) {
            Screens(platform, backStack, crashRecorder)
        }
        Opening(
            version = OpeningVersion.Long,
            dataReady = destination != StartDestination.Loading,
            farmName = farmName,
            versionName = BuildInfo.VERSION_NAME,
            clock = SystemClocks::processUptimeMillis,
        )
    }
}

@Composable
private fun Screens(
    platform: String,
    backStack: SnapshotStateList<Route>,
    crashRecorder: CrashRecorder?,
) {
    val open: (Route) -> Unit = { backStack.add(it) }
    val back: () -> Unit = { backStack.removeLastOrNull() }
    val search: () -> Unit = { backStack.add(Route.Search) }
    // L'aide ouvre l'article de l'écran courant, ou le sommaire si l'écran n'en a pas.
    val help: (Route) -> Unit = { from -> backStack.add(HelpArticles.articleFor(from)?.let { Route.HelpArticle(it.id) } ?: Route.Help) }
    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                Route.Today -> {
                    NavEntry(route) {
                        TodayScreen(platform, onSearch = search, onHelp = { help(route) })
                    }
                }

                Route.Welcome -> {
                    NavEntry(route) {
                        val catalog = koinInject<WelcomeCatalog>()
                        val complete = koinInject<CompleteWelcome>()
                        val viewModel = viewModel { WelcomeViewModel(catalog, complete, onSaveFailure = { crashRecorder?.record(it) }) }
                        WelcomeScreen(viewModel, onSearch = search, onHelp = { help(route) })
                    }
                }

                is Route.Appearance -> {
                    NavEntry(route) {
                        val store = koinInject<AppearanceStore>()
                        val viewModel = viewModel { AppearanceViewModel(store) }
                        AppearanceScreen(viewModel, route.highlight, onBack = back, onSearch = search, onHelp = { help(route) })
                    }
                }

                Route.Search -> {
                    NavEntry(route) {
                        val contributors = koinInject<List<SearchContributor>>()
                        val viewModel = viewModel { SearchViewModel(contributors) }
                        SearchScreen(viewModel, onOpen = open, onBack = back, onHelp = { help(route) })
                    }
                }

                Route.Help -> {
                    NavEntry(route) { HelpScreen(onOpen = open, onBack = back) }
                }

                is Route.HelpArticle -> {
                    NavEntry(route) {
                        val article = HelpArticles.article(route.id)
                        if (article == null) {
                            HelpScreen(onOpen = open, onBack = back)
                        } else {
                            HelpArticleScreen(article, onOpen = open, onBack = back)
                        }
                    }
                }
            }
        },
    )
}

/** Le premier écran de la porte ; `null` tant que le stockage est lu. */
private fun StartDestination.root(): Route? =
    when (this) {
        StartDestination.Loading -> null
        StartDestination.Welcome -> Route.Welcome
        is StartDestination.Today -> Route.Today
    }

/** La porte change de premier écran : la pile repart de lui (pas de retour vers l'accueil fini). */
private fun SnapshotStateList<Route>.resetTo(root: Route?) {
    if (root != null && firstOrNull() != root) {
        clear()
        add(root)
    }
}

private const val PERCENT = 100f
