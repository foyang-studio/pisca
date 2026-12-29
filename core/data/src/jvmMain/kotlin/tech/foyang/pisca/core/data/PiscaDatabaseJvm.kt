package tech.foyang.pisca.core.data

import androidx.room3.Room
import java.io.File
import kotlin.coroutines.CoroutineContext

/** La base de la ferme dans [directory] (le dossier de données du poste), créée s'il le faut. */
public fun piscaDatabase(
    directory: String,
    queryContext: CoroutineContext,
): PiscaDatabase {
    File(directory).mkdirs()
    return piscaDatabaseAt(File(directory, PISCA_DATABASE_FILE).path, queryContext)
}

/** La base du fichier [path] : celle de la ferme, ou celle d'une sauvegarde à restaurer. */
public fun piscaDatabaseAt(
    path: String,
    queryContext: CoroutineContext,
): PiscaDatabase = Room.databaseBuilder<PiscaDatabase>(name = path).onDisk(queryContext)

/** La base de [directory] est-elle plus récente que l'app ? Sans base, non. */
public fun newerPiscaDatabase(directory: String): Boolean {
    val file = File(directory, PISCA_DATABASE_FILE)
    return file.exists() && isNewerThanApp(file.path)
}
