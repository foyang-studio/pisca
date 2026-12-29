package tech.foyang.pisca.app

import android.content.Context
import tech.foyang.pisca.core.data.PISCA_DATABASE_FILE
import tech.foyang.pisca.core.data.newerPiscaDatabase
import tech.foyang.pisca.core.data.piscaDatabase

/** Les données de l'app dans son espace privé Android. */
public fun appStorage(context: Context): AppStorage {
    val app = context.applicationContext
    val database = app.getDatabasePath(PISCA_DATABASE_FILE).absolutePath
    return AppStorage(app.filesDir.absolutePath, database, newerPiscaDatabase(app), piscaDatabase(app, AppDispatchers.io))
}
