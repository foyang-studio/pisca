package tech.foyang.pisca.core.data

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import tech.foyang.pisca.core.data.repository.RoomBatchRepository
import tech.foyang.pisca.core.data.repository.RoomFarmRepository
import tech.foyang.pisca.core.data.repository.RoomTankRepository
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.testing.FixedClock
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Le schéma 1 est figé : des téléphones portent une vraie ferme. `core/testing/fixtures/base-schema-1.sql` est une base
 * écrite par le code de M1, vidée en SQL ; ne la régénère pas. Elle s'ouvre ici comme sur un poste : rien n'est perdu, et
 * Room valide lui-même les tables obtenues. `SchemaOneMigrationTest` fait de même par l'ouverture d'Android.
 */
class MigrationTest {
    private val directory: File = createTempDirectory("pisca-migration").toFile()

    @AfterTest
    fun clean() {
        directory.deleteRecursively()
    }

    private fun script(): List<String> {
        val path = "core/testing/fixtures/base-schema-1.sql"
        return (File("../../$path").takeIf { it.exists() } ?: File(path)).readLines().filter { it.isNotBlank() }
    }

    @Test
    fun `une vraie ferme de M1 migre sans rien perdre, et accepte un lot`() =
        runTest {
            val connection = BundledSQLiteDriver().open(File(directory, PISCA_DATABASE_FILE).path)
            script().forEach { connection.execSQL(it) }
            connection.close()

            val db = piscaDatabase(directory.path, Dispatchers.IO)
            try {
                val writer = LocalWriter(db, FixedClock())
                val farm = RoomFarmRepository(db, writer).farms().single()
                assertEquals("Audrey Aqua Fish" to 180, farm.name to farm.measuringBoxGrams)
                assertEquals(farm.id.value, db.deviceDao().installation()?.activeFarmId)
                val tanks = RoomTankRepository(db, writer).tanks(farm.id)
                assertEquals(listOf(TankShape.Known(1_000), TankShape.Round(80, 100)), tanks.map { it.shape })
                assertEquals(listOf("Bac 1" to 1_000L, "Bac 2" to 503L), tanks.map { it.name to it.volumeLiters })
                // Ce qui attend le serveur l'attend toujours, au caractère près.
                val lines = db.outboxDao().forScope("farm:${farm.id.value}")
                assertEquals(listOf("farm", "tank", "tank"), lines.map { it.entityType })
                assertEquals(listOf(farm.id.value) + tanks.map { it.id.value }, lines.map { it.entityId })
                assertTrue(lines.all { line -> script().any { "'${line.opId}'" in it && "'${line.payload}'" in it } })

                val batches = RoomBatchRepository(db, writer)
                val batch = batches.start(farm.id, BatchDraft(tanks.first().id, HusbandryFixture.STOCKED_ON, 300))
                assertEquals(listOf(batch), batches.batches(farm.id))
                // Le compteur de l'appareil continue après la migration : ferme, deux bacs, puis le lot.
                assertEquals(4, db.deviceDao().sequence("history"))
            } finally {
                db.close()
            }
        }
}
