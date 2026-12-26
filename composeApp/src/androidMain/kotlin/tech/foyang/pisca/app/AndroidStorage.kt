package tech.foyang.pisca.app

import android.content.Context
import tech.foyang.pisca.core.data.piscaDatabase

/** Les données de l'app dans son espace privé Android. */
public fun appStorage(context: Context): AppStorage {
    val app = context.applicationContext
    return AppStorage(app.filesDir.absolutePath) { piscaDatabase(app, AppDispatchers.io) }
}
