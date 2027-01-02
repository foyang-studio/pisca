package tech.foyang.pisca.core.data.backup

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READONLY
import kotlin.time.Instant

/**
 * Copie la base [source] dans [target], sans fermer l'app ni l'empêcher d'écrire : la copie est celle d'un instant, journal
 * WAL compris, en un seul fichier. La source est ouverte en lecture seule.
 */
internal fun hotCopy(
    source: String,
    target: String,
) {
    readOnly(source) { connection ->
        connection.prepare("VACUUM INTO ?").use {
            it.bindText(1, target)
            it.step()
        }
    }
}

/** L'en-tête de la copie [database] : lu dans la copie, il dit ce qu'elle contient, pas ce que l'app a écrit depuis. */
internal fun describe(
    database: String,
    appVersion: String,
    createdAt: Instant,
): BackupHeader =
    readOnly(database) {
        BackupHeader(
            schema = it.number("PRAGMA user_version"),
            appVersion = appVersion,
            createdAt = createdAt,
            farmCount = it.number("SELECT COUNT(*) FROM farm WHERE deletedAt IS NULL"),
            batchCount = it.number("SELECT COUNT(*) FROM batch WHERE deletedAt IS NULL"),
        )
    }

/** SQLite trouve-t-il la base [path] intacte ? */
internal fun isIntact(path: String): Boolean =
    readOnly(path) { connection ->
        connection.prepare("PRAGMA integrity_check").use {
            it.step()
            it.getText(0) == "ok"
        }
    }

private fun <T> readOnly(
    path: String,
    block: (SQLiteConnection) -> T,
): T = BundledSQLiteDriver().open(path, SQLITE_OPEN_READONLY).use(block)

private fun SQLiteConnection.number(sql: String): Int =
    prepare(sql).use {
        it.step()
        it.getLong(0).toInt()
    }
