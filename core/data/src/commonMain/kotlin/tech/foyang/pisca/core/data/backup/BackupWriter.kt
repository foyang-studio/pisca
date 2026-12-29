package tech.foyang.pisca.core.data.backup

import kotlinx.coroutines.withContext
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.put
import okio.BufferedSink
import okio.FileSystem
import okio.HashingSink
import okio.Path
import okio.Path.Companion.toPath
import okio.buffer
import okio.use
import tech.foyang.pisca.core.domain.FarmClock
import kotlin.coroutines.CoroutineContext

/**
 * Écrit toute la ferme dans un seul fichier (US-40) : toutes les fermes de l'appareil, les réglages et le journal de
 * plantage, au format de [BackupFormat]. L'app reste utilisable pendant ce temps.
 *
 * Le fichier n'apparaît sous son nom qu'une fois complet et rendu au disque. Un échec ou une coupure laisse la sauvegarde
 * précédente telle quelle.
 */
public class BackupWriter(
    private val sources: BackupSources,
    private val appVersion: String,
    private val clock: FarmClock,
    private val ioContext: CoroutineContext,
) {
    private val files = FileSystem.SYSTEM

    /** Écrit la sauvegarde dans le fichier [target], qu'elle remplace s'il existe. Son dossier doit exister. */
    public suspend fun write(target: String): BackupHeader =
        withContext(ioContext) {
            // À côté de la cible : un renommage n'est d'un bloc que sur le même disque.
            val work = "$target.partiel".toPath()
            files.deleteRecursively(work)
            files.createDirectory(work)
            try {
                val database = work / BackupFormat.DATABASE
                val header = BackupHeader(hotCopy(sources.database, database.toString()), appVersion, clock.now())
                val file = work / "sauvegarde"
                writeFile(file, header, listOfNotNull(database, copySettings(work), copyCrashJournal(work)))
                files.atomicMove(file, target.toPath())
                header
            } finally {
                files.deleteRecursively(work)
            }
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
        contents: List<Path>,
    ) {
        files.sink(file).buffer().use { out ->
            val hashing = HashingSink.sha256(out)
            val hashed = hashing.buffer()
            hashed.writeUtf8(BackupFormat.MAGIC)
            hashed.writeSized(header.toJson())
            hashed.writeSized(manifest(contents))
            contents.forEach { content -> files.source(content).use { hashed.writeAll(it) } }
            hashed.flush()
            out.write(hashing.hash)
        }
        // Rendu au disque avant de prendre son nom : sinon une coupure de courant laisserait un nom sur un fichier vide.
        files.openReadWrite(file).use { it.flush() }
    }

    private fun manifest(contents: List<Path>): String =
        buildJsonArray {
            contents.forEach { content ->
                addJsonObject {
                    put("name", content.name)
                    put("size", files.metadata(content).size)
                }
            }
        }.toString()

    private fun BufferedSink.writeSized(text: String) {
        val bytes = text.encodeToByteArray()
        writeInt(bytes.size)
        write(bytes)
    }
}
