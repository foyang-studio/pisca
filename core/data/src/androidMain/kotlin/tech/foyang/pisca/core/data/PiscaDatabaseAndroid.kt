package tech.foyang.pisca.core.data

import android.content.Context
import androidx.room3.Room
import kotlin.coroutines.CoroutineContext

/** La base de la ferme dans le dossier des bases de l'app (inclus dans la sauvegarde Android). */
public fun piscaDatabase(
    context: Context,
    queryContext: CoroutineContext,
): PiscaDatabase {
    val app = context.applicationContext
    return Room.databaseBuilder<PiscaDatabase>(app, app.getDatabasePath(PISCA_DATABASE_FILE).absolutePath).onDisk(queryContext)
}
