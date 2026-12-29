package tech.foyang.pisca.core.data

import androidx.room3.Room
import androidx.room3.useReaderConnection
import androidx.room3.useWriterConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import tech.foyang.pisca.core.data.repository.RoomBatchRepository
import tech.foyang.pisca.core.data.repository.RoomFarmCorrection
import tech.foyang.pisca.core.data.repository.RoomFarmPurge
import tech.foyang.pisca.core.data.repository.RoomFarmRepository
import tech.foyang.pisca.core.data.repository.RoomFarmSetup
import tech.foyang.pisca.core.data.repository.RoomFeedingUnits
import tech.foyang.pisca.core.data.repository.RoomHusbandryJournal
import tech.foyang.pisca.core.data.repository.RoomPartyRepository
import tech.foyang.pisca.core.data.repository.RoomProjections
import tech.foyang.pisca.core.data.repository.RoomTankArchive
import tech.foyang.pisca.core.data.repository.RoomTankFeedingSettings
import tech.foyang.pisca.core.data.repository.RoomTankRepository
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.testing.FixedClock

/** Une base réelle, en mémoire sauf demande contraire, avec ses dépôts réels : aucune doublure entre l'écriture et la lecture. */
class TestBase(
    val db: PiscaDatabase =
        Room
            .inMemoryDatabaseBuilder<PiscaDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build(),
) {
    val clock = FixedClock()
    val writer = LocalWriter(db, clock)
    val farms = RoomFarmRepository(db, writer)
    val parties = RoomPartyRepository(db, writer)
    val tanks = RoomTankRepository(db, writer)
    val archive = RoomTankArchive(db, writer)
    val setup = RoomFarmSetup(writer)
    val batches = RoomBatchRepository(db, writer)
    val journal = RoomHusbandryJournal(db, writer)
    val units = RoomFeedingUnits(db, writer)
    val feeding = RoomTankFeedingSettings(db, writer)
    val projections = RoomProjections(writer)
    val correction = RoomFarmCorrection(writer)
    val purge = RoomFarmPurge(db)

    /** Exécute un ordre SQL brut, pour préparer une panne dans un test. */
    suspend fun exec(sql: String) {
        db.useWriterConnection { connection -> connection.usePrepared(sql) { it.step() } }
    }

    /** Nombre de lignes d'une table, toutes fermes et lignes effacées comprises : le témoin d'un test. */
    suspend fun count(table: String): Long =
        db.useReaderConnection { connection ->
            connection.usePrepared("SELECT COUNT(*) FROM $table") {
                it.step()
                it.getLong(0)
            }
        }
}
