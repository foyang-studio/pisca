package tech.foyang.pisca.core.data.write

import androidx.room3.withWriteTransaction
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.entity.InstallationEntity
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.model.PiscaId

/**
 * Seule porte d'écriture de la base : la donnée, ses colonnes communes et sa ligne d'outbox sont
 * écrites dans une même transaction, tout ou rien (ENF-2.2, ADR-009 §1). Les DAO d'écriture ne sont
 * joignables que d'ici (garde `DataRulesTest`).
 */
public class LocalWriter(
    private val db: PiscaDatabase,
    private val clock: FarmClock,
) {
    public suspend fun <T> write(block: suspend WriteScope.() -> T): T =
        db.withWriteTransaction {
            val scope = WriteScope(db, clock.now(), deviceId())
            scope.block().also {
                // Une écriture qui ne laisse pas sa ligne d'outbox n'atteindrait jamais le serveur : refusée, tout est annulé.
                check(!scope.wrote || scope.outboxed) { "Écriture sans ligne d'outbox (ADR-009 §1)" }
            }
        }

    /**
     * Donne un nouveau `deviceId` à la base : après la restauration d'un fichier, une autre copie de la ferme vit peut-être
     * encore ailleurs avec l'ancien (ADR-015 §4). C'est un état de l'appareil : aucune ligne d'outbox.
     */
    internal suspend fun renewDevice() {
        db.withWriteTransaction {
            deviceId()
            db.deviceDao().renew(PiscaId.new().value)
        }
    }

    private suspend fun deviceId(): String =
        db.deviceDao().installation()?.deviceId
            ?: PiscaId.new().value.also { db.deviceDao().insert(InstallationEntity(INSTALLATION, it, activeFarmId = null)) }

    private companion object {
        const val INSTALLATION = 1
    }
}
