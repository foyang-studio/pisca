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
    return Room.databaseBuilder<PiscaDatabase>(name = File(directory, PISCA_DATABASE_FILE).path).onDisk(queryContext)
}

/** La base de [directory] est-elle plus récente que l'app ? Sans base, non. */
public fun newerPiscaDatabase(directory: String): Boolean {
    val file = File(directory, PISCA_DATABASE_FILE)
    return file.exists() && isNewerThanApp(file.path)
}
