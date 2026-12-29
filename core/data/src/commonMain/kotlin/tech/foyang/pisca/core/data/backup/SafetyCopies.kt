package tech.foyang.pisca.core.data.backup

import okio.FileSystem
import okio.Path

/**
 * Les copies des données actuelles gardées dans [root] avant chaque restauration, pour revenir en arrière. Leur ordre
 * vient d'un numéro croissant, jamais de l'heure : l'horloge d'un téléphone recule. La copie qui vient d'être prise porte
 * donc toujours le plus grand numéro, et le tri ne peut pas l'effacer. Sa date se lit dans son en-tête.
 */
internal class SafetyCopies(
    private val root: Path,
    private val files: FileSystem,
) {
    /** Le fichier de la prochaine copie de sûreté. */
    fun sound(): Path = root / "$PREFIX${next(soundCopies())}$SUFFIX"

    /** Ne garde que les [KEPT] copies de sûreté les plus récentes. */
    fun trim() {
        val old = soundCopies().dropLast(KEPT)
        old.forEach { (_, copy) -> files.deleteRecursively(copy) }
    }

    private fun soundCopies() = copies(PREFIX, SUFFIX)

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
        private const val SUFFIX = ".pisca"
        private const val KEPT = 2
    }
}
