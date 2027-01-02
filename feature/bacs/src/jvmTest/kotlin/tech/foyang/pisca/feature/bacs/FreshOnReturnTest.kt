package tech.foyang.pisca.feature.bacs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewFrame
import tech.foyang.pisca.core.designsystem.screen.ScreenPreviewMode
import tech.foyang.pisca.core.domain.tank.ReadTankSheet
import tech.foyang.pisca.core.model.TankId
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Un lot mis dans un bac, ou un nouveau jour, se voit en revenant sur l'écran ou dans l'app. */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class FreshOnReturnTest {
    @BeforeTest
    fun before() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun after() = Dispatchers.resetMain()

    private var reads = 0
    private val readTanks =
        readTanks {
            reads++
            null
        }

    @Test
    fun `la liste se relit a chaque retour`() {
        val model = TanksViewModel(readTanks)
        rereads { TanksScreen(model, onOpen = {}, onDescribeTank = {}, onSearch = {}, onHelp = {}) }
    }

    @Test
    fun `la fiche se relit a chaque retour`() {
        val model = TankDetailViewModel(TankId.new(), ReadTankSheet(readTanks, untouched(), untouched(), untouched()))
        rereads { TankDetailScreen(model, onBack = {}, onStock = {}, onFeeding = {}, onSearch = {}, onHelp = {}) }
    }

    private fun rereads(screen: @Composable () -> Unit) =
        runDesktopComposeUiTest {
            val app = App()
            setContent {
                CompositionLocalProvider(LocalLifecycleOwner provides app) { ScreenPreviewFrame(ScreenPreviewMode.Light, content = screen) }
            }
            waitForIdle()
            assertEquals(1, reads)
            runOnIdle { app.lifecycle.currentState = Lifecycle.State.CREATED }
            runOnIdle { app.lifecycle.currentState = Lifecycle.State.RESUMED }
            waitForIdle()
            assertEquals(2, reads)
        }

    private class App : LifecycleOwner {
        override val lifecycle = LifecycleRegistry.createUnsafe(this).apply { currentState = Lifecycle.State.RESUMED }
    }
}
