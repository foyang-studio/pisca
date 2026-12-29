package tech.foyang.pisca.android

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.os.Looper
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertArrayEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import kotlin.concurrent.thread

/** La vraie activité, sur une base d'une version future dans le dossier des bases d'Android : un message, le fichier intact. */
@RunWith(RobolectricTestRunner::class)
class NewerDataTest {
    @get:Rule(order = 0)
    val reset = MainThreadWatchReset()

    @get:Rule(order = 1)
    val rule = createEmptyComposeRule()

    @Test
    fun `une base plus recente que l'app est refusee sans etre touchee`() {
        val file = ApplicationProvider.getApplicationContext<Context>().getDatabasePath("pisca.db")
        file.parentFile?.mkdirs()
        // Hors du fil principal : l'app y interdit le disque.
        thread { SQLiteDatabase.openOrCreateDatabase(file, null).use { it.version = FUTURE } }.join()
        val before = file.readBytes()
        rule.mainClock.autoAdvance = false
        ActivityScenario.launch(MainActivity::class.java).use {
            pumpUntil { count(opening) == 1 }
            rule.onNode(opening).performClick()
            pumpUntil { count(opening) == 0 && count(hasText("Mets Pisca à jour")) == 1 }
        }
        assertArrayEquals(before, file.readBytes())
    }

    private val opening = hasContentDescription("Pisca")

    private fun count(matcher: SemanticsMatcher) = rule.onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false).size

    private fun pumpUntil(condition: () -> Boolean) {
        val end = System.currentTimeMillis() + TIMEOUT
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "le refus n'est pas arrivé à l'écran" }
            rule.mainClock.advanceTimeByFrame()
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(FRAME_MILLIS)
        }
    }

    private companion object {
        const val FUTURE = 9_999
        const val FRAME_MILLIS = 5L
        const val TIMEOUT = 20_000L
    }
}
