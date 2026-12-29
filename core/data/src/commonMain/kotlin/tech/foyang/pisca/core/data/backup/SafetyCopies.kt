package tech.foyang.pisca.core.data.backup

import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath

/**
 * Les copies des données de [current] gardées dans [root] avant chaque restauration, pour revenir en arrière. Leur ordre
 * vient d'un numéro croissant, jamais de l'heure : l'horloge d'un téléphone recule. La copie qui vient d'être prise porte
 * donc toujours le plus grand numéro, et le tri ne peut pas l'effacer. Sa date se lit dans son en-tête.
 */
internal class SafetyCopies(
    private val root: Path,
    private val current: BackupSources,
    private val files: FileSystem,
) {
    /** Le fichier de la prochaine copie de sûreté. */
    fun sound(): Path = root / "$PREFIX${next(soundCopies())}$SUFFIX"

    /**
     * Copie octet par octet, dans un dossier à part, les fichiers de données qui ne se lisent plus. Le dossier ne prend son nom
     * qu'une fois chaque copie relue.
     */
    fun raw(): Path {
        val target = root / "$RAW${next(rawCopies())}"
        val work = "$target$WORK_SUFFIX".toPath()
        files.createDirectory(work)
        try {
            listOf(current.database, current.settings, current.crashJournal)
                .flatMap { file -> listOf(file) + SIDE_FILES.map { "$file$it" } }
                .map { it.toPath() }
                .filter(files::exists)
                .forEach { files.copyVerified(it, work / it.name) }
            files.atomicMove(work, target)
        } finally {
            files.deleteRecursively(work)
        }
        return target
    }

    /** Ne garde que les [KEPT] copies de sûreté les plus récentes, et la dernière copie brute, qui ne compte pas dedans. */
    fun trim() {
        val old = soundCopies().dropLast(KEPT) + rawCopies().dropLast(1)
        old.forEach { (_, copy) -> files.deleteRecursively(copy) }
    }

    private fun soundCopies() = copies(PREFIX, SUFFIX)

    private fun rawCopies() = copies(RAW, suffix = "")

    /** Les copies nommées [prefix], un numéro, [suffix], de la plus ancienne à la plus récente. */
    private fun copies(
        prefix: String,
        suffix: String,
    ): List<Pair<Long, Path>> =
        files
            .list(root)
            .filter { it.name.startsWith(prefix) && it.name.endsWith(suffix) }
            .mapNotNull { copy ->
                copy.name
                    .removePrefix(prefix)
                    .removeSuffix(suffix)
                    .toLongOrNull()
                    ?.let { it to copy }
            }.sortedBy { (number, _) -> number }

    private fun next(copies: List<Pair<Long, Path>>): Long = (copies.lastOrNull()?.first ?: 0) + 1

    companion object {
        const val PREFIX: String = "avant-restauration-"
        private const val RAW = "${PREFIX}illisible-"
        private const val SUFFIX = ".pisca"
        private const val KEPT = 2
    }
}
