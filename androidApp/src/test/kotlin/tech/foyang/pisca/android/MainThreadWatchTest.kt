package tech.foyang.pisca.android

import android.os.StrictMode
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * L'app de débogage surveille son fil principal (Q5). Sur la JVM, seuls les accès au disque qui passent par Android se
 * voient (chercher un dossier de l'app, par exemple) ; une lecture directe d'un fichier ne se voit que sur un appareil.
 */
@RunWith(RobolectricTestRunner::class)
class MainThreadWatchTest {
    @get:Rule
    val reset = MainThreadWatchReset()

    @Test
    fun `un appel lent sur le fil principal arrete l'app de debogage`() {
        ActivityScenario.launch(MainActivity::class.java).use {
            val stopped = assertThrows(RuntimeException::class.java) { StrictMode.noteSlowCall("calcul lent") }
            assertEquals(true, stopped.message.orEmpty().contains("StrictMode"))
        }
    }
}
