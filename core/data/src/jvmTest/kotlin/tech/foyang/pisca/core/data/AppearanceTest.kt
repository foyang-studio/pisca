package tech.foyang.pisca.core.data

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.data.settings.DataStoreAppearance
import tech.foyang.pisca.core.model.Appearance
import tech.foyang.pisca.core.model.ThemeMode
import tech.foyang.pisca.core.testing.FixedClock
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.minutes

/** L'apparence sur un vrai fichier DataStore : défaut, changement daté, relance, fichier abîmé. */
class AppearanceTest {
    private val clock = FixedClock()
    private val directory = Files.createTempDirectory("appearance").toFile()

    @AfterTest
    fun cleanUp() {
        directory.deleteRecursively()
    }

    private class Opened(
        val appearance: DataStoreAppearance,
        val store: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>,
        val job: Job,
    )

    private fun TestScope.open(): Opened {
        val job = Job()
        val scope = CoroutineScope(coroutineContext + job)
        val store = DataStoreAppearance.store(directory.path, scope)
        return Opened(DataStoreAppearance(store, clock), store, job)
    }

    @Test
    fun `sans reglage, l'apparence par defaut`() =
        runTest {
            val opened = open()
            assertEquals(Appearance(), opened.appearance.appearance.first())
            opened.job.cancelAndJoin()
        }

    @Test
    fun `un changement est date a l'horloge injectee et survit a une relance`() =
        runTest {
            val first = open()
            clock.advance(5.minutes)
            val saved =
                first.appearance.update {
                    it.copy(theme = ThemeMode.Dark, palette = "Lagune", typePairing = "Lisible", textScalePercent = 130)
                }
            val expected = Appearance(ThemeMode.Dark, "Lagune", "Lisible", 130, clock.now())
            assertEquals(expected, saved)
            assertEquals(expected, first.appearance.appearance.first())
            first.job.cancelAndJoin()

            val again = open()
            assertEquals(expected, again.appearance.appearance.first())
            again.appearance.update { it.copy(palette = null) }
            assertEquals(
                null,
                again.appearance.appearance
                    .first()
                    .palette,
            )
            again.job.cancelAndJoin()
        }

    @Test
    fun `une taille hors bornes est refusee et rien n'est ecrit`() =
        runTest {
            val opened = open()
            assertFailsWith<IllegalArgumentException> { opened.appearance.update { it.copy(textScalePercent = 200) } }
            assertEquals(Appearance(), opened.appearance.appearance.first())
            opened.job.cancelAndJoin()
        }

    @Test
    fun `un fichier abime se lit comme le defaut de chaque champ`() =
        runTest {
            val opened = open()
            opened.store.edit {
                it[stringPreferencesKey("theme")] = "violet"
                it[intPreferencesKey("textScalePercent")] = 400
                it[stringPreferencesKey("palette")] = "Basalte"
            }
            assertEquals(Appearance(palette = "Basalte"), opened.appearance.appearance.first())
            opened.job.cancelAndJoin()
        }
}
