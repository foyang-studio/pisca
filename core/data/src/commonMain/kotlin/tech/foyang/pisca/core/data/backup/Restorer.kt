package tech.foyang.pisca.core.data.backup

import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.withContext
import okio.Path
import okio.Path.Companion.toPath
import tech.foyang.pisca.core.data.PiscaDatabase
import tech.foyang.pisca.core.data.repository.RoomFarmRepository
import tech.foyang.pisca.core.data.repository.RoomProjections
import tech.foyang.pisca.core.data.write.LocalWriter
import tech.foyang.pisca.core.domain.FarmClock
import kotlin.coroutines.CoroutineContext

/**
 * Restaure un fichier de sauvegarde à la place des données actuelles (US-41), en deux temps : [prepare], puis [commit]
 * après la confirmation de l'éleveur, ou [cancel]. **Après [commit], l'app doit se relancer aussitôt, processus compris** :
 * l'échange se fait au démarrage ([RestoreFolder.finish]), sur une base que plus personne ne tient, et ce qui serait saisi
 * d'ici là serait perdu.
 *
 * @param backups écrit la copie de sûreté des données actuelles.
 * @param openDatabase ouvre avec Room, donc met au schéma de l'app, la base du chemin donné.
 */
public class Restorer(
    private val folder: RestoreFolder,
    private val backups: BackupWriter,
    private val clock: FarmClock,
    private val ioContext: CoroutineContext,
    private val openDatabase: (String) -> PiscaDatabase,
) {
    private val files = folder.files
    private val reader = BackupReader(files)

    /**
     * Contrôle le fichier [path] et prépare ses données à part, sans rien changer aux données actuelles.
     *
     * @throws RestoreRefusedException si le fichier ne se restaure pas.
     */
    public suspend fun prepare(path: String): PreparedRestore =
        withContext(ioContext) {
            val backup = reader.check(path.toPath())
            val current = current()
            if (current == CurrentData.Newer) throw RestoreRefusedException(RestoreRefusal.CurrentNewer)
            val work = folder.newWork()
            var prepared: PreparedRestore? = null
            try {
                CONTENTS.forEach { reader.extract(backup, it, work / it) }
                prepared = adopt(work, backup.header, current == CurrentData.Unreadable)
                files.list(work).forEach(files::sync)
                prepared
            } finally {
                if (prepared == null) files.deleteRecursively(work)
            }
        }

    /**
     * Garde une copie des données actuelles, puis décide la restauration. Rend le chemin de cette copie, s'il y avait des
     * données : un fichier de sauvegarde ou, si elles ne se lisent plus, un dossier de leurs fichiers bruts. Un échec laisse
     * les données actuelles en l'état.
     *
     * @param acceptRawCopy l'éleveur sait que ses données actuelles ne se lisent plus
     *   ([PreparedRestore.currentUnreadable]) et accepte que seule une copie brute en soit gardée. Sans effet si elles se
     *   lisent.
     * @throws RestoreRefusedException si elles ne se lisent plus et que [acceptRawCopy] est faux.
     */
    public suspend fun commit(
        prepared: PreparedRestore,
        acceptRawCopy: Boolean = false,
    ): String? =
        withContext(ioContext) {
            // L'état est relu : il a pu changer depuis la préparation.
            val safety =
                when (current()) {
                    CurrentData.None -> {
                        null
                    }

                    CurrentData.Sound -> {
                        folder.safety.sound().also { backups.write(it.toString()) }
                    }

                    CurrentData.Unreadable -> {
                        if (!acceptRawCopy) throw RestoreRefusedException(RestoreRefusal.CurrentUnreadable)
                        folder.safety.raw()
                    }

                    CurrentData.Newer -> {
                        throw RestoreRefusedException(RestoreRefusal.CurrentNewer)
                    }
                }
            folder.decide(prepared.work)
            folder.safety.trim()
            safety?.toString()
        }

    /** Abandonne une restauration préparée. */
    public suspend fun cancel(prepared: PreparedRestore) {
        withContext(ioContext) { files.deleteRecursively(prepared.work) }
    }

    private fun current(): CurrentData = CurrentData.of(folder.current.database, files)

    /** Fait de la base extraite dans [work] celle de cet appareil : schéma de l'app, nouveau `deviceId`, totaux recalculés. */
    private suspend fun adopt(
        work: Path,
        header: BackupHeader,
        currentUnreadable: Boolean,
    ): PreparedRestore {
        val path = (work / BackupFormat.DATABASE).toString()
        if (!sound(path)) throw RestoreRefusedException(RestoreRefusal.Damaged)
        val db = openDatabase(path)
        try {
            val writer = LocalWriter(db, clock)
            writer.renewDevice()
            val farms = RoomFarmRepository(db, writer).farms()
            val corrected = farms.sumOf { RoomProjections(writer).rebuild(it.id) }
            return PreparedRestore(header, farms.map { it.name }, corrected, currentUnreadable, work)
        } finally {
            db.close()
            // En un seul fichier : l'échange n'en déplace qu'un. Room vide son journal en se fermant ; sortir du mode WAL le garantit.
            BundledSQLiteDriver().open(path).use { open -> open.prepare("PRAGMA journal_mode = DELETE").use { it.step() } }
        }
    }

    private fun sound(path: String): Boolean =
        try {
            isIntact(path)
        } catch (_: SQLiteException) {
            false
        }

    private companion object {
        val CONTENTS = listOf(BackupFormat.DATABASE, BackupFormat.SETTINGS, BackupFormat.CRASH_JOURNAL)
    }
}
