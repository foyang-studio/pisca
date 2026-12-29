package tech.foyang.pisca.core.data.backup

import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import tech.foyang.pisca.core.model.PiscaId

/**
 * Où une restauration se prépare, se décide et se termine, dans [directory], le dossier des fichiers de l'app :
 * 1. elle se prépare dans un dossier `restauration.….partiel`, sans toucher aux données de [current] ;
 * 2. elle se décide d'un bloc, quand ce dossier prend le nom `restauration` ;
 * 3. elle se termine au démarrage suivant, par [finish], avant que rien n'ouvre la base ni les réglages.
 *
 * Coupée avant la décision, elle n'a pas eu lieu. Coupée après, [finish] reprend où il en était : l'app ouvre toujours les
 * anciennes données ou les nouvelles, jamais un mélange.
 */
public class RestoreFolder internal constructor(
    directory: String,
    internal val current: BackupSources,
    internal val files: FileSystem,
) {
    public constructor(directory: String, current: BackupSources) : this(directory, current, FileSystem.SYSTEM)

    private val root = directory.toPath()
    private val decided = root / DECIDED

    /** Un dossier de travail neuf. */
    internal fun newWork(): Path = workName().also { files.createDirectories(it) }

    /** Décide la restauration préparée dans [work] ; une autre, décidée mais pas encore terminée, est abandonnée. */
    internal fun decide(work: Path) {
        if (files.exists(decided)) files.atomicMove(decided, workName())
        files.atomicMove(work, decided)
    }

    /** Le fichier de la copie de sûreté prise à [at], en millisecondes UTC. */
    internal fun safetyCopy(at: Long): Path = root / "$SAFETY$at$SAFETY_SUFFIX"

    /** Ne garde que les [SAFETY_KEPT] copies de sûreté les plus récentes. */
    internal fun trimSafetyCopies() {
        files
            .list(root)
            .filter { it.name.startsWith(SAFETY) && it.name.endsWith(SAFETY_SUFFIX) }
            .sortedByDescending {
                it.name
                    .removePrefix(SAFETY)
                    .removeSuffix(SAFETY_SUFFIX)
                    .toLongOrNull()
            }.drop(SAFETY_KEPT)
            .forEach { files.delete(it) }
    }

    /**
     * Termine la restauration décidée avant l'arrêt de l'app, s'il y en a une, et efface celles qui ne l'ont pas été.
     * À appeler à chaque démarrage, avant toute ouverture de la base et des réglages.
     */
    public fun finish() {
        if (!files.exists(root)) return
        // Des copies entières de la ferme, laissées par une app tuée.
        files
            .list(root)
            .filter { (it.name.startsWith("$DECIDED.") || it.name.startsWith(SAFETY)) && it.name.endsWith(WORK_SUFFIX) }
            .forEach { files.deleteRecursively(it) }
        if (!files.exists(decided)) return
        replace(BackupFormat.DATABASE, current.database.toPath())
        replace(BackupFormat.SETTINGS, current.settings.toPath())
        replace(BackupFormat.CRASH_JOURNAL, current.crashJournal.toPath())
        files.deleteRecursively(decided)
    }

    /** Déjà remplacé avant une coupure, ou absent de la sauvegarde : rien à faire. */
    private fun replace(
        name: String,
        target: Path,
    ) {
        val restored = decided / name
        if (!files.exists(restored)) return
        // Avant l'échange : le journal de l'ancienne base serait versé dans la nouvelle à son ouverture.
        SIDE_FILES.forEach { files.delete("$target$it".toPath()) }
        target.parent?.let(files::createDirectories)
        files.atomicMove(restored, target)
    }

    private fun workName(): Path = root / "$DECIDED.${PiscaId.new().value}$WORK_SUFFIX"

    private companion object {
        const val DECIDED = "restauration"
        const val SAFETY = "avant-restauration-"
        const val SAFETY_SUFFIX = ".pisca"
        const val SAFETY_KEPT = 2

        /** Ce que SQLite peut laisser à côté d'une base. */
        val SIDE_FILES = listOf("-wal", "-shm", "-journal")
    }
}
