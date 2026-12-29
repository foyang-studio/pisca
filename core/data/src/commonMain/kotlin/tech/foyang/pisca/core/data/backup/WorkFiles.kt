package tech.foyang.pisca.core.data.backup

import okio.FileSystem
import okio.HashingSource
import okio.IOException
import okio.Path
import okio.blackholeSink
import okio.buffer
import okio.use

/** La fin du nom d'un dossier de travail : ce qu'une app tuée en laisse est à effacer. */
internal const val WORK_SUFFIX: String = ".partiel"

/** Ce que SQLite peut laisser à côté d'une base. */
internal val SIDE_FILES: List<String> = listOf("-wal", "-shm", "-journal")

/** Rend [file] au disque. Sans cela, une coupure de courant peut laisser un nom sur un fichier vide. */
internal fun FileSystem.sync(file: Path) {
    openReadWrite(file).use { it.flush() }
}

/** Copie [source] octet par octet dans [target], rendu au disque, puis relit la copie : même taille et même empreinte. */
internal fun FileSystem.copyVerified(
    source: Path,
    target: Path,
) {
    val size = metadata(source).size
    val hash =
        HashingSource.sha256(source(source)).use { read ->
            sink(target).buffer().use { it.writeAll(read) }
            read.hash
        }
    sync(target)
    val copied =
        HashingSource.sha256(source(target)).use { read ->
            read.buffer().readAll(blackholeSink())
            read.hash
        }
    if (metadata(target).size != size || copied != hash) throw IOException("copie infidèle : $target")
}
