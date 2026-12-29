package tech.foyang.pisca.core.data.backup

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READONLY

/**
 * Copie la base [source] dans [target], sans fermer l'app ni l'empêcher d'écrire : la copie est celle d'un instant, journal
 * WAL compris, en un seul fichier. La source est ouverte en lecture seule. Rend le numéro de schéma de la base.
 */
internal fun hotCopy(
    source: String,
    target: String,
): Int =
    BundledSQLiteDriver().open(source, SQLITE_OPEN_READONLY).use { connection ->
        connection.prepare("VACUUM INTO ?").use {
            it.bindText(1, target)
            it.step()
        }
        connection.prepare("PRAGMA user_version").use {
            it.step()
            it.getLong(0).toInt()
        }
    }
