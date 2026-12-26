package tech.foyang.pisca.feature.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.domain.settings.AppearanceStore
import tech.foyang.pisca.core.model.Appearance
import tech.foyang.pisca.core.model.ThemeMode
import tech.foyang.pisca.feature.settings.appearance.AppearanceUiState
import tech.foyang.pisca.feature.settings.appearance.AppearanceViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AppearanceViewModelTest {
    /** Un magasin en mémoire : le vrai, sur fichier, est éprouvé par `AppearanceTest` (core:data). */
    private class MemoryStore(
        initial: Appearance = Appearance(),
    ) : AppearanceStore {
        val current = MutableStateFlow(initial)
        override val appearance: Flow<Appearance> = current

        override suspend fun update(change: (Appearance) -> Appearance): Appearance = change(current.value).also { current.value = it }
    }

    @BeforeTest
    fun main() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun reset() {
        Dispatchers.resetMain()
    }

    @Test
    fun `chaque choix est enregistre et relu aussitot`() =
        runTest {
            val store = MemoryStore()
            val vm = AppearanceViewModel(store)
            assertEquals(AppearanceUiState(ThemeMode.System, PiscaPalette.Default, PiscaTypePairing.Default, 100), vm.state.value)

            vm.selectPalette(PiscaPalette.Argile)
            vm.selectTypePairing(PiscaTypePairing.Lisible)
            vm.selectTheme(ThemeMode.Dark)
            vm.setTextScale(115)

            assertEquals(Appearance(ThemeMode.Dark, "Argile", "Lisible", 115), store.current.value)
            assertEquals(AppearanceUiState(ThemeMode.Dark, PiscaPalette.Argile, PiscaTypePairing.Lisible, 115), vm.state.value)
        }

    @Test
    fun `la taille du texte reste dans ses bornes`() =
        runTest {
            val store = MemoryStore()
            val vm = AppearanceViewModel(store)
            vm.setTextScale(300)
            assertEquals(130, vm.state.value?.textScalePercent)
            vm.setTextScale(10)
            assertEquals(85, vm.state.value?.textScalePercent)
        }

    @Test
    fun `un nom qui ne designe plus rien revient au defaut`() =
        runTest {
            val vm = AppearanceViewModel(MemoryStore(Appearance(palette = "Corail", typePairing = "Gothique")))
            assertEquals(PiscaPalette.Default, vm.state.value?.palette)
            assertEquals(PiscaTypePairing.Default, vm.state.value?.typePairing)
        }
}
