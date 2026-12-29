package tech.foyang.pisca.core.data

import android.content.Context
import androidx.room3.Room
import kotlin.coroutines.CoroutineContext

/**
 * La base de la ferme dans le dossier des bases de l'app (inclus dans la sauvegarde Android). Son chemin est trouvé
 * tout de suite, car cela touche le disque ; la base, elle, ne s'ouvre qu'à l'appel de la fabrique.
 */
public fun piscaDatabase(
    context: Context,
    queryContext: CoroutineContext,
): () -> PiscaDatabase {
    val app = context.applicationContext
    val path = app.getDatabasePath(PISCA_DATABASE_FILE).absolutePath
    return { piscaDatabaseAt(app, path, queryContext) }
}

/** La base du fichier [path] : celle de la ferme, ou celle d'une sauvegarde à restaurer. */
public fun piscaDatabaseAt(
    context: Context,
    path: String,
    queryContext: CoroutineContext,
): PiscaDatabase = Room.databaseBuilder<PiscaDatabase>(context.applicationContext, path).onDisk(queryContext)

/**
 * La base du téléphone est-elle plus récente que l'app ? Le chemin est trouvé tout de suite ; la lecture, à l'appel. Sans
 * base, non.
 */
public fun newerPiscaDatabase(context: Context): () -> Boolean {
    val file = context.applicationContext.getDatabasePath(PISCA_DATABASE_FILE)
    return { file.exists() && isNewerThanApp(file.path) }
}
