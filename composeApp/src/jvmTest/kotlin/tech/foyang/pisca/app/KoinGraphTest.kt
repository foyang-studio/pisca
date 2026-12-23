package tech.foyang.pisca.app

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import tech.foyang.pisca.core.domain.farm.ReadFarmName
import tech.foyang.pisca.core.domain.search.SearchContributor
import tech.foyang.pisca.core.domain.settings.AppearanceStore
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.ResolveStart
import tech.foyang.pisca.core.domain.welcome.StartDestination
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class KoinGraphTest {
    /**
     * Compense l'absence de contrôle du graphe à la compilation (ADR-001 §3.2) : le graphe réel, sur
     * une vraie base dans un dossier vide, résout tout ce que les écrans demandent, et sa porte mène à
     * l'accueil.
     */
    @Test
    fun `le graphe se résout sur un dossier vide, et la porte mène à l'accueil`() {
        val directory = Files.createTempDirectory("pisca")
        val koin = startKoin { modules(appModule(appStorage(directory.toString()))) }.koin
        try {
            koin.get<WelcomeCatalog>()
            koin.get<CompleteWelcome>()
            koin.get<ReadFarmName>()
            koin.get<AppearanceStore>()
            assertEquals(2, koin.get<List<SearchContributor>>().size)
            val start = runBlocking { koin.get<ResolveStart>().destination.first { it != StartDestination.Loading } }
            assertEquals(StartDestination.Welcome, start)
        } finally {
            stopKoin()
            directory.toFile().deleteRecursively()
        }
    }
}
