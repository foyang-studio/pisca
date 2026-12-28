package tech.foyang.pisca.android

import android.app.Application
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tech.foyang.pisca.core.data.PISCA_DATABASE_FILE
import tech.foyang.pisca.core.data.piscaDatabase
import tech.foyang.pisca.core.data.repository.RoomFarmRepository
import tech.foyang.pisca.core.data.repository.RoomTankRepository
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.model.TankShape
import java.io.File
import kotlin.time.Instant

/**
 * La base d'un téléphone resté au schéma 1 s'ouvre par le chemin d'Android, son contexte et son dossier des bases, sans
 * rien perdre. L'application de test est vide : la vraie ouvrirait la base avant que celle de M1 soit posée.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class SchemaOneMigrationTest {
    @get:Rule
    val reset = MainThreadWatchReset()

    @Test
    fun `une vraie ferme de M1 migre sans rien perdre`() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Application>()
            val file = context.getDatabasePath(PISCA_DATABASE_FILE).also { it.parentFile?.mkdirs() }
            val connection = BundledSQLiteDriver().open(file.path)
            File("../core/testing/fixtures/base-schema-1.sql").readLines().filter { it.isNotBlank() }.forEach { connection.execSQL(it) }
            connection.close()

            val db = piscaDatabase(context, Dispatchers.IO)()
            try {
                val writer = LocalWriter(db, FarmClock { Instant.fromEpochSeconds(1_800_000_000) })
                val farm = RoomFarmRepository(db, writer).farms().single()
                assertEquals("Audrey Aqua Fish" to 180, farm.name to farm.measuringBoxGrams)
                val tanks = RoomTankRepository(db, writer).tanks(farm.id)
                assertEquals(listOf(TankShape.Known(1_000), TankShape.Round(80, 100)), tanks.map { it.shape })
                val lines = db.outboxDao().forScope("farm:${farm.id.value}")
                assertEquals(listOf(farm.id.value) + tanks.map { it.id.value }, lines.map { it.entityId })
                assertEquals(0, db.batchDao().batches(farm.id.value).size)
                assertEquals(0, db.husbandryDao().closures(farm.id.value).size)
            } finally {
                db.close()
            }
        }
}
