package tech.foyang.pisca.core.data

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tech.foyang.pisca.core.data.repository.RoomBatchRepository
import tech.foyang.pisca.core.data.repository.RoomFarmRepository
import tech.foyang.pisca.core.data.repository.RoomFeedingUnits
import tech.foyang.pisca.core.data.repository.RoomHusbandryJournal
import tech.foyang.pisca.core.data.repository.RoomTankArchive
import tech.foyang.pisca.core.data.repository.RoomTankFeedingSettings
import tech.foyang.pisca.core.data.repository.RoomTankRepository
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.domain.engine.meal.OverReferenceSettings
import tech.foyang.pisca.core.domain.engine.ration.FeedingPace
import tech.foyang.pisca.core.domain.engine.ration.RationTable
import tech.foyang.pisca.core.domain.husbandry.BatchDraft
import tech.foyang.pisca.core.domain.husbandry.EntryKind
import tech.foyang.pisca.core.domain.husbandry.FeedingUnit
import tech.foyang.pisca.core.domain.husbandry.HusbandryEntry
import tech.foyang.pisca.core.domain.husbandry.WeighingSample
import tech.foyang.pisca.core.domain.tank.FeedingChoices
import tech.foyang.pisca.core.model.CurrencyCode
import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.species.FeedingMode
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
                assertEquals("clarias-gariepinus", batch.speciesId)
                assertEquals(HusbandryFixture.TODAY, batches.close(farm.id, batch.id).closedOn)
                assertEquals(batch, batches.reopen(farm.id, batch.id))
                // La boîte de l'accueil, enregistrée avant les unités, devient une unité avec son poids, une seule fois.
                val units = RoomFeedingUnits(db, writer)
                assertEquals(listOf(true to null), units.units(farm.id).map { it.measuringBox to it.name })
                assertEquals(units.units(farm.id).map { it.id.value to 180L }, units.weights(farm.id).map { it.unitId to it.fullG })
                // Le compteur de l'appareil continue après la migration : ferme, deux bacs, le lot, sa clôture, sa
                // réouverture, la boîte et son poids.
                assertEquals(8, db.deviceDao().sequence("history"))
                val archive = RoomTankArchive(db, writer)
                assertEquals(emptyList(), archive.archived(farm.id))
                archive.archive(farm.id, tanks.last().id)
                assertEquals(listOf(tanks.last()), archive.archived(farm.id))
            } finally {
                db.close()
            }
        }

    @Test
    fun `une base de la version 2 garde ses unités, leurs poids et ses repas`() =
        runTest {
            val connection = BundledSQLiteDriver().open(File(directory, PISCA_DATABASE_FILE).path)
            connection.createAt(schema(2))
            val farmId = "0194527e-6c80-7000-8000-000000000001"
            val unitId = "0194527e-6c80-7000-8000-000000000003"
            connection.execSQL(
                "INSERT INTO farm VALUES ('$farmId', NULL, 'CM', 'Africa/Douala', 'clarias', 1, NULL, 1, 1, 'd', 'saisie', NULL, NULL)",
            )
            connection.execSQL("INSERT INTO feeding_unit VALUES ('$unitId', '$farmId', 'bol', 1, 2, 'd', 'saisie', NULL, NULL)")
            connection.execSQL(
                "INSERT INTO unit_weight_event (id, farmId, unitId, fullG, effectiveFrom, appliesToPast, " +
                    "occurredAt, zoneId, recordedAt, seq, deviceId, source) " +
                    "VALUES ('w', '$farmId', '$unitId', 150, '2027-01-11T06:00', 0, 1, 'Africa/Douala', 1, 3, 'd', 'saisie')",
            )
            connection.close()

            val db = piscaDatabase(directory.path, Dispatchers.IO)
            try {
                val units = RoomFeedingUnits(db, LocalWriter(db, FixedClock()))
                val farm = FarmId.of(farmId)
                assertEquals(listOf(FeedingUnit(PiscaId.of(unitId), "bol")), units.units(farm))
                assertEquals(listOf(150L), units.weights(farm).map { it.fullG })
            } finally {
                db.close()
            }
        }

    @Test
    fun `une base de la version 3 garde son lot ouvert et ses réglages, puis le clôture et archive un bac`() =
        runTest {
            val connection = BundledSQLiteDriver().open(File(directory, PISCA_DATABASE_FILE).path)
            connection.createAt(schema(3))
            val farmId = "0194527e-6c80-7000-8000-000000000001"
            val tankId = "0194527e-6c80-7000-8000-000000000002"
            val otherId = "0194527e-6c80-7000-8000-000000000003"
            val batchId = "0194527e-6c80-7000-8000-000000000004"
            connection.execSQL(
                "INSERT INTO farm VALUES ('$farmId', 'A', 'CM', 'Africa/Douala', 'clarias', 1, NULL, 1, 1, 'd', 'saisie', NULL, NULL)",
            )
            for ((id, seq) in listOf(tankId to 2, otherId to 3)) {
                connection.execSQL(
                    "INSERT INTO tank VALUES ('$id', '$farmId', 'Bac $seq', 'tarp', 'known', NULL, NULL, NULL, NULL, 4000, " +
                        "'satiety', 1, $seq, 'd', 'saisie', NULL, NULL)",
                )
            }
            connection.execSQL(
                "INSERT INTO tank_feeding VALUES ('$tankId', '$farmId', '[\"06:30\",\"17:00\"]', 'economy', 'field', NULL, '[]', " +
                    "1, NULL, NULL, 1, 4, 'd', 'saisie', NULL, NULL)",
            )
            connection.execSQL(
                "INSERT INTO batch VALUES ('$batchId', '$farmId', '$tankId', '2026-07-20', 300, NULL, NULL, NULL, NULL, " +
                    "1, 5, 'd', 'saisie', NULL, NULL)",
            )
            connection.execSQL("INSERT INTO batch_totals VALUES ('$batchId', '$farmId', 4, 0, 0, 1500, 0)")
            connection.close()

            val db = piscaDatabase(directory.path, Dispatchers.IO)
            try {
                val writer = LocalWriter(db, FixedClock())
                val farm = FarmId.of(farmId)
                val tanks = RoomTankRepository(db, writer)
                assertEquals(listOf(tankId, otherId), tanks.tanks(farm).map { it.id.value })
                val choices = RoomTankFeedingSettings(db, writer).choices(farm, TankId.of(tankId))
                assertEquals(listOf(LocalTime(6, 30), LocalTime(17, 0)), choices.times)
                assertEquals(FeedingPace.Economy to RationTable.Field, choices.pace to choices.table)

                val batches = RoomBatchRepository(db, writer)
                val open = batches.batches(farm).single()
                assertEquals(batchId to null, open.id.value to open.closedOn)
                assertEquals(300, open.details.stockedCount)
                val totals = checkNotNull(db.batchDao().totals(farmId, batchId))
                assertEquals(4L to 1_500L, totals.deaths to totals.fedG)

                assertEquals(HusbandryFixture.TODAY, batches.close(farm, open.id).closedOn)
                RoomTankArchive(db, writer).archive(farm, TankId.of(tankId))
                assertEquals(listOf(otherId), tanks.tanks(farm).map { it.id.value })
                assertEquals(listOf(open.id), batches.batches(farm).map { it.id })
            } finally {
                db.close()
            }
        }

    @Test
    fun `une base de la version 4 garde ses lignes, donne au lot l'espèce de sa ferme et renomme ses champs`() =
        runTest {
            val connection = BundledSQLiteDriver().open(File(directory, PISCA_DATABASE_FILE).path)
            connection.createAt(schema(4))
            val farmId = "0194527e-6c80-7000-8000-000000000001"
            val tankId = "0194527e-6c80-7000-8000-000000000002"
            val batchId = "0194527e-6c80-7000-8000-000000000004"
            val saleId = "0194527e-6c80-7000-8000-000000000005"
            val weighingId = "0194527e-6c80-7000-8000-000000000006"
            connection.execSQL(
                "INSERT INTO farm VALUES ('$farmId', 'A', 'CM', 'Africa/Douala', 'clarias', 1, NULL, 1, 1, 'd', 'saisie', NULL, NULL)",
            )
            connection.execSQL(
                "INSERT INTO tank (id, farmId, name, type, shape, volumeLiters, feedingMode, recordedAt, seq, deviceId, source) " +
                    "VALUES ('$tankId', '$farmId', 'Bac 1', 'tarp', 'known', 4000, 'satiety', 1, 2, 'd', 'saisie')",
            )
            connection.execSQL(
                "INSERT INTO tank_feeding VALUES ('$tankId', '$farmId', '[\"06:30\"]', 'economy', 'blended', 2.5, '[]', " +
                    "0, '30.5', 4, 1, 3, 'd', 'saisie', NULL, NULL)",
            )
            connection.execSQL(
                "INSERT INTO batch VALUES ('$batchId', '$farmId', '$tankId', '2026-07-20', 300, NULL, NULL, NULL, NULL, " +
                    "1, 4, 'd', 'saisie', NULL, NULL)",
            )
            connection.execSQL(
                "INSERT INTO sale_event (id, farmId, batchId, count, weightG, occurredAt, zoneId, recordedAt, seq, deviceId, source) " +
                    "VALUES ('$saleId', '$farmId', '$batchId', 40, 24000, 1790000000000, 'Africa/Douala', 1, 5, 'd', 'saisie')",
            )
            connection.execSQL("UPDATE batch SET fingerlingPriceMinor = 50, currency = 'XAF'")
            connection.execSQL(
                "INSERT INTO weighing_event (id, farmId, batchId, fish, totalG, occurredAt, zoneId, recordedAt, seq, deviceId, source) " +
                    "VALUES ('$weighingId', '$farmId', '$batchId', 10, 6000, 1790000000000, 'Africa/Douala', 1, 6, 'd', 'saisie')",
            )
            val waiting =
                listOf(
                    Triple("batch", batchId, """{"v":2,"fingerlingPriceMinor":50,"changedFields":["farmId","fingerlingPriceMinor"]}"""),
                    Triple("weighing_event", weighingId, """{"v":1,"fish":10,"totalG":6000}"""),
                    Triple("feeding_unit", "u", """{"v":2,"name":"\"fish\": 1"}"""),
                )
            waiting.forEachIndexed { index, (type, id, payload) ->
                connection.execSQL(
                    "INSERT INTO outbox (opId, seq, scope, entityType, entityId, kind, payload, occurredAt, attempts) " +
                        "VALUES ('op$index', ${index + 101}, 'farm:$farmId', '$type', '$id', 'upsert', '$payload', 1, 0)",
                )
            }
            connection.close()

            val db = piscaDatabase(directory.path, Dispatchers.IO)
            try {
                val writer = LocalWriter(db, FixedClock())
                val farm = FarmId.of(farmId)
                val tank = TankId.of(tankId)
                val feeding = RoomTankFeedingSettings(db, writer)
                val choices = feeding.choices(farm, tank)
                val expected =
                    FeedingChoices(
                        times = listOf(LocalTime(6, 30)),
                        pace = FeedingPace.Economy,
                        table = RationTable.Blended,
                        ownPct = 2.5,
                        overReference = OverReferenceSettings(false, ExactDecimal.parse("30.5"), 4),
                    )
                assertEquals(expected, choices)
                val batch = RoomBatchRepository(db, writer).batches(farm).single()
                val sales = RoomHusbandryJournal(db, writer).events(farm, batch.id, setOf(EntryKind.Sale))
                assertEquals(listOf(saleId to HusbandryEntry.Sale(40, 24_000)), sales.map { it.id.value to it.entry })
                assertEquals("clarias" to Money(50, CurrencyCode.of("XAF")), batch.speciesId to batch.details.unitPrice)
                val weighing = RoomHusbandryJournal(db, writer).events(farm, batch.id, setOf(EntryKind.Weighing)).single()
                assertEquals(HusbandryEntry.Weighing(WeighingSample.Together(10, 6_000)), weighing.entry)
                assertEquals(
                    listOf(
                        """{"v":2,"unitPriceMinor":50,"changedFields":["farmId","unitPriceMinor","speciesId"],"speciesId":"clarias"}""",
                        """{"v":1,"count":10,"totalG":6000}""",
                        waiting.last().third,
                    ),
                    db.outboxDao().forScope("farm:$farmId").map { it.payload },
                )

                feeding.save(farm, tank, FeedingMode.Satiety, choices.copy(table = null))
                assertEquals(null, feeding.choices(farm, tank).table)
            } finally {
                db.close()
            }
        }
}
