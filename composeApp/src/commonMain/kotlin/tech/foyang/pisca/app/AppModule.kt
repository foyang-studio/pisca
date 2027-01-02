package tech.foyang.pisca.app

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import tech.foyang.pisca.core.data.farm.RoomActiveFarm
import tech.foyang.pisca.core.data.repository.RoomBatchRepository
import tech.foyang.pisca.core.data.repository.RoomFarmCorrection
import tech.foyang.pisca.core.data.repository.RoomFarmRepository
import tech.foyang.pisca.core.data.repository.RoomFarmSetup
import tech.foyang.pisca.core.data.repository.RoomFeedingUnits
import tech.foyang.pisca.core.data.repository.RoomHusbandryJournal
import tech.foyang.pisca.core.data.repository.RoomTankFeedingSettings
import tech.foyang.pisca.core.data.repository.RoomTankRepository
import tech.foyang.pisca.core.data.settings.DeviceSettings
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.domain.farm.ActiveFarm
import tech.foyang.pisca.core.domain.farm.CorrectFarm
import tech.foyang.pisca.core.domain.farm.FarmCorrection
import tech.foyang.pisca.core.domain.farm.FarmRepository
import tech.foyang.pisca.core.domain.farm.ReadFarmDraft
import tech.foyang.pisca.core.domain.farm.ReadFarmName
import tech.foyang.pisca.core.domain.feeding.OpenFeeding
import tech.foyang.pisca.core.domain.feeding.SaveFeeding
import tech.foyang.pisca.core.domain.husbandry.BatchRepository
import tech.foyang.pisca.core.domain.husbandry.FeedingUnits
import tech.foyang.pisca.core.domain.husbandry.HusbandryJournal
import tech.foyang.pisca.core.domain.husbandry.MarkFed
import tech.foyang.pisca.core.domain.husbandry.NoteAppetite
import tech.foyang.pisca.core.domain.husbandry.UndoFed
import tech.foyang.pisca.core.domain.search.SearchContributor
import tech.foyang.pisca.core.domain.settings.AppearanceStore
import tech.foyang.pisca.core.domain.settings.OpeningMemory
import tech.foyang.pisca.core.domain.stocking.FarmPacks
import tech.foyang.pisca.core.domain.stocking.OpenStocking
import tech.foyang.pisca.core.domain.stocking.StockTank
import tech.foyang.pisca.core.domain.tank.ReadCurrentBatches
import tech.foyang.pisca.core.domain.tank.ReadTankSheet
import tech.foyang.pisca.core.domain.tank.ReadTanks
import tech.foyang.pisca.core.domain.tank.TankFeedingSettings
import tech.foyang.pisca.core.domain.tank.TankRepository
import tech.foyang.pisca.core.domain.today.MealGestures
import tech.foyang.pisca.core.domain.today.ReadFarmDay
import tech.foyang.pisca.core.domain.today.ReadTankDay
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.FarmSetup
import tech.foyang.pisca.core.domain.welcome.ResolveStart
import tech.foyang.pisca.core.domain.welcome.WelcomeCatalog
import tech.foyang.pisca.core.domain.welcome.WelcomeMemory
import tech.foyang.pisca.core.packs.EmbeddedFarmPacks
import tech.foyang.pisca.core.packs.PackWelcomeCatalog
import tech.foyang.pisca.feature.help.HelpSearchContributor
import tech.foyang.pisca.feature.settings.search.SettingsSearchContributor

/**
 * Le graphe de l'app : l'horloge (R7), la base et ses dépôts, les cas d'usage de l'accueil, l'apparence
 * et les contributeurs de la recherche unique. Les ViewModels sont créés par les écrans, qui en
 * tirent les dépendances d'ici.
 */
public fun appModule(storage: AppStorage): Module =
    module {
        single<FarmClock> { systemClock }
        // Vit autant que l'app : la ferme active et l'apparence y sont lues en continu.
        single<CoroutineScope> { CoroutineScope(SupervisorJob() + AppDispatchers.default) }
        single { storage.database() }
        single { LocalWriter(get(), get()) }
        single { RoomActiveFarm(get(), get(), get()) } bind ActiveFarm::class
        single<FarmRepository> { RoomFarmRepository(get(), get()) }
        single<TankRepository> { RoomTankRepository(get(), get()) }
        single<FarmSetup> { RoomFarmSetup(get()) }
        single<WelcomeCatalog> { PackWelcomeCatalog() }
        factory { CompleteWelcome(get()) }
        single { ResolveStart(get(), get()) }
        single { StartGate(storage.newerDatabase, AppDispatchers.io) { get<ResolveStart>() } }
        factory { ReadFarmName(get(), get()) }
        factory { ReadFarmDraft(get(), get(), get()) }
        single<BatchRepository> { RoomBatchRepository(get(), get()) }
        single<FarmPacks> { EmbeddedFarmPacks(get()) }
        factory { OpenStocking(get(), get(), get(), get(), get(), get()) }
        factory { StockTank(get()) }
        single<HusbandryJournal> { RoomHusbandryJournal(get(), get()) }
        single<TankFeedingSettings> { RoomTankFeedingSettings(get(), get()) }
        single<FeedingUnits> { RoomFeedingUnits(get(), get()) }
        factory { ReadCurrentBatches(get(), get(), get(), get()) }
        factory { ReadTanks(get(), get(), get(), get()) }
        factory { ReadTankDay(get(), get(), get()) }
        factory { ReadFarmDay(get(), get(), get(), get(), get(), get()) }
        factory { MealGestures(MarkFed(get()), NoteAppetite(get()), UndoFed(get())) }
        factory { OpenFeeding(get(), get(), get(), get(), get()) }
        factory { SaveFeeding(get()) }
        factory { ReadTankSheet(get(), get(), get(), get()) }
        single<FarmCorrection> { RoomFarmCorrection(get()) }
        factory { CorrectFarm(get(), get()) }
        single { DeviceSettings.inDirectory(storage.directory, get(), get(), storage::finishRestore) }
        single<AppearanceStore> { get<DeviceSettings>().appearance }
        single<OpeningMemory> { get<DeviceSettings>().opening }
        single<WelcomeMemory> { get<DeviceSettings>().welcome }
        single<List<SearchContributor>> { listOf(HelpSearchContributor(), SettingsSearchContributor()) }
    }
