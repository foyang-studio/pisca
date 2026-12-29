package tech.foyang.pisca.core.data.backup

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.HashingSink
import okio.Path
import okio.Path.Companion.toPath
import okio.buffer
import okio.use
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.model.PiscaId
import kotlin.coroutines.CoroutineContext
import kotlin.time.Duration.Companion.days

/**
 * Écrit toute la ferme dans un seul fichier (US-40) : toutes les fermes de l'appareil, les réglages et le journal de
 * plantage, au format de [BackupFormat]. L'app reste utilisable pendant ce temps.
 *
 * Le fichier n'apparaît sous son nom qu'une fois complet et rendu au disque. Un échec ou une coupure laisse la sauvegarde
 * précédente telle quelle. Deux sauvegardes en même temps ne se gênent pas : la dernière finie prend le nom.
 */
public class BackupWriter internal constructor(
    private val sources: BackupSources,
    private val appVersion: String,
    private val clock: FarmClock,
    private val ioContext: CoroutineContext,
    private val files: FileSystem,
) {
    public constructor(
        sources: BackupSources,
        appVersion: String,
        clock: FarmClock,
        ioContext: CoroutineContext,
    ) : this(sources, appVersion, clock, ioContext, FileSystem.SYSTEM)

    /** Windows refuse deux renommages simultanés vers le même nom. */
    private val naming = Mutex()

    /** Écrit la sauvegarde dans le fichier [target], qu'elle remplace s'il existe. Son dossier doit exister. */
    public suspend fun write(target: String): BackupHeader =
        withContext(ioContext) {
            val destination = target.toPath()
            deleteAbandoned(destination)
            // À côté de la cible : un renommage n'est d'un bloc que sur le même disque.
            val work = "$destination.${PiscaId.new().value}$WORK_SUFFIX".toPath()
            files.createDirectory(work)
            try {
                val database = work / BackupFormat.DATABASE
                hotCopy(sources.database, database.toString())
                val header = describe(database.toString(), appVersion, clock.now())
                val file = work / "sauvegarde"
                writeFile(file, header, listOfNotNull(database, copySettings(work), copyCrashJournal(work)))
                naming.withLock { files.atomicMove(file, destination) }
                header
            } finally {
                files.deleteRecursively(work)
            }
        }

    /** Ce qu'une app tuée au milieu d'une sauvegarde a laissé : une copie entière de la ferme. Une sauvegarde en cours est plus jeune. */
    private fun deleteAbandoned(destination: Path) {
        val limit = (clock.now() - ABANDONED_AFTER).toEpochMilliseconds()
        files
            .list(checkNotNull(destination.parent) { "chemin sans dossier : $destination" })
            .filter { it.name.startsWith("${destination.name}.") && it.name.endsWith(WORK_SUFFIX) }
            .filter { work -> files.metadataOrNull(work)?.lastModifiedAtMillis?.let { it < limit } == true }
            .forEach { files.deleteRecursively(it) }
    }

    /** DataStore remplace son fichier d'un bloc à chaque écriture : une copie simple n'en voit jamais la moitié. */
    private fun copySettings(work: Path): Path? =
        sources.settings.toPath().takeIf(files::exists)?.let { source ->
            (work / BackupFormat.SETTINGS).also { files.copy(source, it) }
        }

    private fun copyCrashJournal(work: Path): Path? =
        sources.crashJournal.takeIf { files.exists(it.toPath()) }?.let { source ->
            (work / BackupFormat.CRASH_JOURNAL).also { hotCopy(source, it.toString()) }
        }

    private fun writeFile(
        file: Path,
        header: BackupHeader,
        paths: List<Path>,
    ) {
        val contents = paths.map { BackupContent(it.name, checkNotNull(files.metadata(it).size)) }
        files.sink(file).buffer().use { out ->
            val hashing = HashingSink.sha256(out)
            val hashed = hashing.buffer()
            hashed.write(BackupFormat.opening(header, contents))
            paths.forEach { path -> files.source(path).use { hashed.writeAll(it) } }
            hashed.flush()
            out.write(hashing.hash)
        }
        files.sync(file)
    }

    private companion object {
        val ABANDONED_AFTER = 1.days
    }
}
