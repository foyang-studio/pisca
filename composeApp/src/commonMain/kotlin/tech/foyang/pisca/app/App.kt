package tech.foyang.pisca.app

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.compose.KoinIsolatedContext
import org.koin.compose.getKoin
import org.koin.compose.koinInject
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.opening.OpeningVersion
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.CorrectFarm
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.farm.ReadFarmDraft
import tech.foyang.pisca.core.domain.farm.ReadFarmName
import tech.foyang.pisca.core.domain.search.SearchContributor
import tech.foyang.pisca.core.domain.settings.AppearanceStore
import tech.foyang.pisca.core.domain.settings.OpeningMemory
import tech.foyang.pisca.core.domain.stocking.OpenStocking
import tech.foyang.pisca.core.domain.stocking.StockTank
import tech.foyang.pisca.core.domain.tank.ReadTankSheet
import tech.foyang.pisca.core.domain.tank.ReadTanks
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.StartDestination
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory
import tech.foyang.pisca.core.model.Appearance
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.SettingKey
import tech.foyang.pisca.core.model.ThemeMode
import tech.foyang.pisca.core.platform.SystemClocks
import tech.foyang.pisca.core.ui.opening.Opening
import tech.foyang.pisca.core.ui.start.NewerDataScreen
import tech.foyang.pisca.feature.bacs.TankDetailScreen
import tech.foyang.pisca.feature.bacs.TankDetailViewModel
import tech.foyang.pisca.feature.bacs.TanksScreen
import tech.foyang.pisca.feature.bacs.TanksViewModel
import tech.foyang.pisca.feature.help.HelpArticles
import tech.foyang.pisca.feature.help.screen.HelpArticleScreen
import tech.foyang.pisca.feature.help.screen.HelpScreen
import tech.foyang.pisca.feature.help.search.SearchScreen
import tech.foyang.pisca.feature.help.search.SearchViewModel
import tech.foyang.pisca.feature.settings.SettingsScreen
import tech.foyang.pisca.feature.settings.appearance.AppearanceScreen
import tech.foyang.pisca.feature.settings.appearance.AppearanceViewModel
import tech.foyang.pisca.feature.settings.appearance.toUiState
import tech.foyang.pisca.feature.settings.farm.FarmSettingsScreen
import tech.foyang.pisca.feature.settings.farm.FarmSettingsViewModel
import tech.foyang.pisca.feature.settings.welcome.WelcomeScreen
import tech.foyang.pisca.feature.settings.welcome.WelcomeViewModel
import tech.foyang.pisca.feature.stocking.StockingScreen
import tech.foyang.pisca.feature.stocking.StockingViewModel
import tech.foyang.pisca.feature.today.TodayScreen
import tech.foyang.pisca.feature.today.TodayViewModel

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
 * La porte ([StartGate], puis `ResolveStart`) choisit le premier écran : l'accueil tant qu'il n'y a ni ferme ni bac,
 * Aujourd'hui ensuite, ou le refus d'une base plus récente que l'app. Pendant la lecture du stockage, l'ouverture attend,
 * sans dévoiler. L'écran ouvert est tenu à jour pour le journal de plantage.
 *
 * [graph] vient du point d'entrée : l'activité peut se recréer, le graphe non.
 *
 * @param build ce qui distingue une version de l'app de la précédente (le `versionCode` sur Android).
 * @param onDarkBackdrop dit, à chaque changement, si ce qui est sous les boutons du système est sombre : toujours pendant
 *   l'ouverture, puis selon le thème de l'app, qui peut différer de celui du téléphone. L'heure et la batterie, elles, sont
 *   toujours sur l'eau.
 */
@Composable
public fun App(
    graph: AppGraph,
    crashRecorder: CrashRecorder? = null,
    build: String = BuildInfo.VERSION_NAME,
    onDarkBackdrop: (Boolean) -> Unit = {},
) {
    KoinIsolatedContext(graph.koin) {
        val appearance by koinInject<AppearanceStore>().appearance.collectAsStateWithLifecycle(null)
        val look = appearance?.toUiState()
        val dark =
            when (look?.theme) {
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
                ThemeMode.System, null -> isSystemInDarkTheme()
            }
        var openingGone by rememberSaveable { mutableStateOf(false) }
        val darkBackdrop = dark || !openingGone
        LaunchedEffect(darkBackdrop) { onDarkBackdrop(darkBackdrop) }
        PiscaTheme(
            palette = look?.palette ?: PiscaPalette.Default,
            typePairing = look?.typePairing ?: PiscaTypePairing.Default,
            darkTheme = dark,
            textScale = (look?.textScalePercent ?: Appearance.DEFAULT_TEXT_SCALE_PERCENT) / PERCENT,
        ) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                AppContent(crashRecorder, build, onOpeningGone = { openingGone = true })
            }
        }
    }
}

@Composable
private fun AppContent(
    crashRecorder: CrashRecorder?,
    build: String,
    onOpeningGone: () -> Unit,
) {
    val destination by koinInject<StartGate>().destination.collectAsStateWithLifecycle(StartDestination.Loading)
    // Le nom se lit dans la base : seulement quand la porte l'a ouverte.
    val koin = getKoin()
    val farmName by produceState("", destination) {
        if (destination is StartDestination.Today) value = koin.get<ReadFarmName>()().orEmpty()
    }
    val stack = rememberSaveable(saver = RouteStack.Saver) { RouteStack() }
    LaunchedEffect(destination) { destination.root()?.let(stack::resetTo) }
    LaunchedEffect(stack.top) { crashRecorder?.screen = stack.top?.toString() }
    // Le temps de lire ce qui a été vu, l'image du splash système reste : ni attente ajoutée, ni version choisie au hasard.
    val memory = koinInject<OpeningMemory>()
    val appScope = koinInject<CoroutineScope>()
    var opening by rememberSaveable { mutableStateOf<OpeningVersion?>(null) }
    LaunchedEffect(memory) { if (opening == null) opening = openingFor(build, memory.lastSeen()) }
    val firstScreen = rememberFirstScreen(stack.top)
    Box {
        if (stack.top != null) {
            // La seule marge du système de toute l'app : barres, encoche et clavier. Les écrans n'en ajoutent aucune.
            // L'ouverture, elle, couvre tout l'écran. Derrière l'heure et la batterie, toujours claires, il y a toujours
            // l'eau de la palette, même quand l'en-tête a défilé.
            Box(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.safeDrawing)
                    .background(PiscaTheme.scenery.header.top),
            )
            Box(Modifier.safeDrawingPadding()) { Screens(stack, crashRecorder, firstScreen::read) }
        }
        Opening(
            version = opening ?: OpeningVersion.None,
            dataReady = opening != null && destination != StartDestination.Loading && firstScreen.ready,
            farmName = farmName,
            versionName = BuildInfo.VERSION_NAME,
            clock = SystemClocks::processUptimeMillis,
            onSeen = { appScope.launch { memory.markSeen(build) } },
            onGone = onOpeningGone,
        )
    }
}

@Composable
private fun Screens(
    stack: RouteStack,
    crashRecorder: CrashRecorder?,
    onFirstRead: () -> Unit,
) {
    WithDestinationBar(stack) { underBar ->
        StackDisplay(stack) { Screen(it, stack, crashRecorder, underBar, onFirstRead) }
    }
}

@Composable
private fun Screen(
    route: Route,
    stack: RouteStack,
    crashRecorder: CrashRecorder?,
    underBar: PaddingValues,
    onFirstRead: () -> Unit,
) {
    val search: () -> Unit = { stack.open(Route.Search) }
    // L'aide ouvre l'article de l'écran courant, ou le sommaire si l'écran n'en a pas.
    val help: () -> Unit = { stack.open(HelpArticles.articleFor(route)?.let { Route.HelpArticle(it.id) } ?: Route.Help) }
    when (route) {
        Route.Today -> {
            val activeFarm = koinInject<ActiveFarm>()
            val farms = koinInject<FarmRepository>()
            val tanks = koinInject<TankRepository>()
            TodayScreen(
                viewModel {
                    TodayViewModel(activeFarm, farms, tanks)
                },
                onSearch = search,
                onHelp = help,
                onRead = onFirstRead,
                contentPadding = underBar,
            )
        }

        Route.Welcome -> {
            val catalog = koinInject<WelcomeCatalog>()
            val complete = koinInject<CompleteWelcome>()
            val memory = koinInject<WelcomeMemory>()
            val viewModel = viewModel { WelcomeViewModel(catalog, complete, memory, onSaveFailure = { crashRecorder?.record(it) }) }
            WelcomeScreen(viewModel, onSearch = search, onHelp = help, onRead = onFirstRead)
        }

        // Ni recherche ni aide : elles mènent à des écrans qui ouvriraient la base.
        Route.NewerData -> {
            NewerDataScreen()
        }

        Route.Settings -> {
            SettingsScreen(onOpen = stack::open, onSearch = search, onHelp = help, contentPadding = underBar)
        }

        is Route.FarmSettings -> {
            val catalog = koinInject<WelcomeCatalog>()
            val read = koinInject<ReadFarmDraft>()
            val correct = koinInject<CorrectFarm>()
            val viewModel = viewModel { FarmSettingsViewModel(catalog, read, correct, onSaveFailure = { crashRecorder?.record(it) }) }
            FarmSettingsScreen(viewModel, route.highlight, remember(stack) { StackFarmNavigation(stack, search, help) })
        }

        is Route.Appearance -> {
            val store = koinInject<AppearanceStore>()
            AppearanceScreen(viewModel { AppearanceViewModel(store) }, route.highlight, stack::back, search, help)
        }

        Route.Tanks -> {
            val readTanks = koinInject<ReadTanks>()
            TanksScreen(
                viewModel { TanksViewModel(readTanks, onFailure = { crashRecorder?.record(it) }) },
                onOpen = { stack.open(Route.TankDetail(it)) },
                onDescribeTank = { stack.open(Route.FarmSettings(SettingKey.Tanks)) },
                onSearch = search,
                onHelp = help,
                contentPadding = underBar,
            )
        }

        is Route.TankDetail -> {
            val readSheet = koinInject<ReadTankSheet>()
            TankDetailScreen(
                viewModel { TankDetailViewModel(route.tankId, readSheet, onFailure = { crashRecorder?.record(it) }) },
                onBack = stack::back,
                onStock = { stack.open(Route.Stocking(route.tankId)) },
                onSearch = search,
                onHelp = help,
            )
        }

        is Route.Stocking -> {
            val open = koinInject<OpenStocking>()
            val stock = koinInject<StockTank>()
            val viewModel = viewModel { StockingViewModel(route.tankId, open, stock, onFailure = { crashRecorder?.record(it) }) }
            StockingScreen(viewModel, remember(stack) { StackStockingNavigation(stack, route, search, help) })
        }

        Route.Search -> {
            val contributors = koinInject<List<SearchContributor>>()
            SearchScreen(
                viewModel { SearchViewModel(contributors, AppDispatchers.default) },
                onOpen = stack::open,
                onBack = stack::back,
                onHelp = help,
            )
        }

        Route.Help -> {
            HelpScreen(onOpen = stack::open, onBack = stack::back)
        }

        is Route.HelpArticle -> {
            Article(route.id, stack)
        }
    }
}

/** L'article [id], ou le sommaire s'il n'existe pas. */
@Composable
private fun Article(
    id: String,
    stack: RouteStack,
) {
    val article = HelpArticles.article(id)
    if (article == null) {
        HelpScreen(onOpen = stack::open, onBack = stack::back)
    } else {
        HelpArticleScreen(article, onOpen = stack::open, onBack = stack::back)
    }
}

/** Longue tant que l'ouverture de cette version n'a pas été vue sur cet appareil, courte ensuite (ADR-004). */
internal fun openingFor(
    build: String,
    lastSeen: String?,
): OpeningVersion = if (lastSeen == build) OpeningVersion.Short else OpeningVersion.Long

/** Le premier écran de la porte ; `null` tant que le stockage est lu. */
private fun StartDestination.root(): Route? =
    when (this) {
        StartDestination.Loading -> null
        StartDestination.Welcome -> Route.Welcome
        StartDestination.NewerData -> Route.NewerData
        is StartDestination.Today -> Route.Today
    }

private const val PERCENT = 100f
