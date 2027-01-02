package tech.foyang.pisca.app

import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.backup.BackupSources
import tech.foyang.pisca.core.data.backup.RestoreFolder
import tech.foyang.pisca.core.data.settings.DataStoreAppearance

/**
 * Où l'app garde ses données : le dossier des fichiers (apparence, journal de plantage) et la base de
 * la ferme, ouverte à la première demande. [newerDatabase] dit, avant toute ouverture, si elle vient d'une version plus
 * récente de l'app. Chaque plateforme fournit le sien (`appStorage`).
 *
 * Rien ne s'ouvre avant [finishRestore] : une restauration décidée avant la relance se termine d'abord.
 */
public class AppStorage internal constructor(
    internal val directory: String,
    databasePath: String,
    newerDatabase: () -> Boolean,
    database: () -> PiscaDatabase,
) {
    /** Une fois par démarrage ; qui arrive pendant ce temps attend. Un échec est retenté à la demande suivante. */
    private val restored by lazy {
        val current = BackupSources(databasePath, "$directory/${DataStoreAppearance.FILE_NAME}", "$directory/${CrashRecorder.FILE_NAME}")
        RestoreFolder(directory, current).finish()
    }

    internal val newerDatabase: () -> Boolean = {
        finishRestore()
        newerDatabase()
    }

    internal val database: () -> PiscaDatabase = {
        finishRestore()
        database()
    }

    internal fun finishRestore(): Unit = restored
}
