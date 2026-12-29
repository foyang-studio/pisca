package tech.foyang.pisca.app

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

/** L'app entière sur une base d'une version future : un message, pas de plantage, et le fichier intact. */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class NewerDataTest {
    private val directory = Files.createTempDirectory("pisca").toFile()
    private val file = File(directory, "pisca.db")

    @BeforeTest
    fun mainThread() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun clean() {
        Dispatchers.resetMain()
        directory.deleteRecursively()
    }

    @Test
    fun `l'app dit de se mettre à jour, et ne touche pas à la ferme`() {
        BundledSQLiteDriver().open(file.path).use {
            it.execSQL("CREATE TABLE futur (x TEXT)")
            it.execSQL("PRAGMA user_version = 9999")
        }
        val before = file.readBytes()
        val graph = AppGraph(appStorage(directory.path))
        try {
            runDesktopComposeUiTest {
                mainClock.autoAdvance = false
                setContent { App(graph) }
                passes("l'app ne démarre pas") { count(opening) == 1 }
                onNode(opening).performClick()
                passes("l'ouverture reste") { count(opening) == 0 }
                assertEquals(1, count(isHeading() and hasText("Mets Pisca à jour")))
                assertEquals(1, count(hasText("Rien n’a été effacé", substring = true)))
                assertEquals(0, count(hasClickAction()), "un bouton mènerait à un écran qui ouvre la base")
            }
        } finally {
            graph.koin.close()
        }
        assertContentEquals(before, file.readBytes())
    }

    private val opening = hasContentDescription("Pisca")

    private fun ComposeUiTest.count(matcher: SemanticsMatcher) =
        onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).size

    private fun ComposeUiTest.passes(
        problem: String,
        condition: () -> Boolean,
    ) {
        val end = System.currentTimeMillis() + TIMEOUT
        while (!condition()) {
            check(System.currentTimeMillis() < end) { problem }
            mainClock.advanceTimeByFrame()
            Thread.sleep(FRAME_MILLIS)
        }
    }

    private companion object {
        const val TIMEOUT = 20_000L
        const val FRAME_MILLIS = 5L
    }
}
