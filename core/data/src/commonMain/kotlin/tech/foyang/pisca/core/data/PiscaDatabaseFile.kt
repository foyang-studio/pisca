package tech.foyang.pisca.core.data

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READONLY
import kotlin.coroutines.CoroutineContext

/** Le fichier de la base de la ferme, à inclure dans la sauvegarde. */
public const val PISCA_DATABASE_FILE: String = "pisca.db"

/** Le schéma que cette version de l'app sait lire. */
internal const val PISCA_SCHEMA_VERSION: Int = 1

/**
 * La base à [path] vient-elle d'une version plus récente de Pisca ? Room planterait en l'ouvrant : à demander avant lui
 * (`tests.md` §2.5). Lue en lecture seule, elle n'est ni migrée ni modifiée. Le fichier doit exister.
 */
internal fun isNewerThanApp(path: String): Boolean =
    BundledSQLiteDriver().open(path, SQLITE_OPEN_READONLY).use { connection ->
        connection.prepare("PRAGMA user_version").use {
            it.step()
            it.getLong(0) > PISCA_SCHEMA_VERSION
        }
    }

/**
 * La base sur disque, sur le pilote SQLite embarqué (la même version de SQLite partout) ; les requêtes
 * tournent dans [queryContext], hors du fil de l'interface.
 */
internal fun RoomDatabase.Builder<PiscaDatabase>.onDisk(queryContext: CoroutineContext): PiscaDatabase =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(queryContext)
        .build()
