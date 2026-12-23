package tech.foyang.pisca.core.data

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.coroutines.CoroutineContext

/** Le fichier de la base de la ferme, à inclure dans la sauvegarde. */
public const val PISCA_DATABASE_FILE: String = "pisca.db"

/**
 * La base sur disque, sur le pilote SQLite embarqué (la même version de SQLite partout) ; les requêtes
 * tournent dans [queryContext], hors du fil de l'interface.
 */
internal fun RoomDatabase.Builder<PiscaDatabase>.onDisk(queryContext: CoroutineContext): PiscaDatabase =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(queryContext)
        .build()
