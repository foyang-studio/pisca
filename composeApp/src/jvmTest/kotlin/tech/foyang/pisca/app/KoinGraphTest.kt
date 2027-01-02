package tech.foyang.pisca.app

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import tech.foyang.pisca.core.domain.farm.ReadFarmName
import tech.foyang.pisca.core.domain.feeding.OpenFeeding
import tech.foyang.pisca.core.domain.feeding.SaveFeeding
import tech.foyang.pisca.core.domain.search.SearchContributor
import tech.foyang.pisca.core.domain.settings.AppearanceStore
import tech.foyang.pisca.core.domain.settings.OpeningMemory
import tech.foyang.pisca.core.domain.stocking.OpenStocking
import tech.foyang.pisca.core.domain.stocking.StockTank
import tech.foyang.pisca.core.domain.tank.ReadTankSheet
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.ResolveStart
import tech.foyang.pisca.core.domain.welcome.StartDestination
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class KoinGraphTest {
    /**
     * Compense l'absence de contrôle du graphe à la compilation (ADR-001 §3.2) : le graphe réel, sur
     * une vraie base dans un dossier vide, résout tout ce que les écrans demandent, et sa porte mène à
     * l'accueil.
     */
    @Test
    fun `le graphe se résout sur un dossier vide, et la porte mène à l'accueil`() {
        val directory = Files.createTempDirectory("pisca")
        val graph = AppGraph(appStorage(directory.toString())).koin
        val koin = graph.koin
        try {
            koin.get<WelcomeCatalog>()
            koin.get<CompleteWelcome>()
            koin.get<ReadFarmName>()
            koin.get<AppearanceStore>()
            koin.get<OpenStocking>()
            koin.get<StockTank>()
            koin.get<ReadTankSheet>()
            koin.get<OpenFeeding>()
            koin.get<SaveFeeding>()
            assertNull(runBlocking { koin.get<OpeningMemory>().lastSeen() })
            assertNull(runBlocking { koin.get<WelcomeMemory>().read() })
            assertEquals(2, koin.get<List<SearchContributor>>().size)
            val start = runBlocking { koin.get<ResolveStart>().destination.first { it != StartDestination.Loading } }
            assertEquals(StartDestination.Welcome, start)
        } finally {
            graph.close()
            directory.toFile().deleteRecursively()
        }
    }
}
