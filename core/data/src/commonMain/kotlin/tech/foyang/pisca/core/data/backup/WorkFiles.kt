package tech.foyang.pisca.core.data.backup

import okio.FileSystem
import okio.Path
import okio.use

/** La fin du nom d'un dossier de travail : ce qu'une app tuée en laisse est à effacer. */
internal const val WORK_SUFFIX: String = ".partiel"

/** Ce que SQLite peut laisser à côté d'une base. */
internal val SIDE_FILES: List<String> = listOf("-wal", "-shm", "-journal")

/** Rend [file] au disque. Sans cela, une coupure de courant peut laisser un nom sur un fichier vide. */
internal fun FileSystem.sync(file: Path) {
    openReadWrite(file).use { it.flush() }
}
