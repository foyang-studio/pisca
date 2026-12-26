package tech.foyang.pisca.core.data

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tech.foyang.pisca.core.data.repository.RoomBatchRepository
import tech.foyang.pisca.core.data.repository.RoomFarmRepository
import tech.foyang.pisca.core.data.repository.RoomTankRepository
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.testing.FixedClock
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Une base de M1, créée par le schéma versionné `1.json` et remplie, s'ouvre au schéma courant : rien n'est perdu, et Room
 * valide lui-même les tables obtenues à l'ouverture (`tests.md` §2.5). L'artefact de test de migration de Room n'est pas
 * une dépendance du projet : l'ouverture réelle fait le même contrôle.
 */
class MigrationTest {
    private val directory: File = createTempDirectory("pisca-migration").toFile()

    @AfterTest
    fun clean() {
        directory.deleteRecursively()
    }

    private fun schema(version: Int): JsonObject {
        val path = "schemas/tech.foyang.pisca.core.data.PiscaDatabase/$version.json"
        val file = File(path).takeIf { it.exists() } ?: File("core/data/$path")
        return Json
            .parseToJsonElement(file.readText())
            .jsonObject
            .getValue("database")
            .jsonObject
    }

    private fun SQLiteConnection.createAt(schema: JsonObject) {
        for (entity in schema.getValue("entities").jsonArray.map { it.jsonObject }) {
            val table = entity.getValue("tableName").jsonPrimitive.content
            val indices = entity["indices"]?.jsonArray.orEmpty().map { it.jsonObject }
            for (sql in (listOf(entity) + indices).map { it.getValue("createSql").jsonPrimitive.content }) {
                execSQL(sql.replace("\${TABLE_NAME}", table))
            }
        }
        schema.getValue("setupQueries").jsonArray.forEach { execSQL(it.jsonPrimitive.content) }
        execSQL("PRAGMA user_version = ${schema.getValue("version").jsonPrimitive.content}")
    }

    @Test
    fun `une base de M1 passe au schéma courant sans rien perdre, et accepte un lot`() =
        runTest {
            val farmId = "0194527e-6c80-7000-8000-000000000001"
            val tankId = "0194527e-6c80-7000-8000-000000000002"
            val connection = BundledSQLiteDriver().open(File(directory, PISCA_DATABASE_FILE).path)
            connection.createAt(schema(1))
            connection.execSQL(
                "INSERT INTO farm VALUES ('$farmId', 'Audrey Aqua Fish', 'CM', 'Africa/Douala', 'clarias', 1, 180, 1, 1, 'd', 'saisie', NULL, NULL)",
            )
            connection.execSQL(
                "INSERT INTO tank (id, farmId, name, type, shape, volumeLiters, feedingMode, recordedAt, seq, deviceId, source) " +
                    "VALUES ('$tankId', '$farmId', 'Bac 1', 'tarp', 'known', 4000, 'satiety', 1, 2, 'd', 'saisie')",
            )
            connection.execSQL("INSERT INTO local_sequence VALUES ('history', 2)")
            connection.execSQL("INSERT INTO installation VALUES (1, 'd', '$farmId')")
            connection.close()

            val db = piscaDatabase(directory.path, Dispatchers.IO)
            try {
                val writer = LocalWriter(db, FixedClock())
                val farm = RoomFarmRepository(db, writer).farms().single()
                assertEquals(listOf(farmId, "Audrey Aqua Fish", 180), listOf(farm.id.value, farm.name, farm.measuringBoxGrams))
                val tank = RoomTankRepository(db, writer).tanks(farm.id).single()
                assertEquals(tankId, tank.id.value)
                val batches = RoomBatchRepository(db, writer)
                val batch = batches.start(farm.id, BatchDraft(tank.id, HusbandryFixture.STOCKED_ON, 300))
                assertEquals(listOf(batch), batches.batches(farm.id))
                // Le compteur de l'appareil continue après la migration.
                assertEquals(3, db.deviceDao().sequence("history"))
            } finally {
                db.close()
            }
        }
}
