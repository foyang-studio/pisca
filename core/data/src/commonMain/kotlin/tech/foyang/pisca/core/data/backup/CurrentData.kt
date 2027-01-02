package tech.foyang.pisca.core.data.backup

import androidx.sqlite.SQLiteException
import okio.FileSystem
import okio.Path.Companion.toPath
import tech.foyang.pisca.core.data.isNewerThanApp
import kotlin.time.Instant

/** Ce que la restauration va remplacer. */
internal enum class CurrentData {
    None,
    Sound,

    /** SQLite n'en tire plus une copie saine : seuls ses fichiers se copient. */
    Unreadable,

    /** Écrite par une version plus récente de Pisca : elle n'est pas abîmée, et ne se remplace pas. */
    Newer,
    ;

    companion object {
        /**
         * L'état de la base [path]. Ni elle ni son `-wal` ne changent ; SQLite peut refaire son `-shm`, un index sans donnée.
         */
        fun of(
            path: String,
            files: FileSystem,
        ): CurrentData {
            val size = files.metadataOrNull(path.toPath())?.size ?: return None
            // Sans l'ouvrir : à côté d'une base vide, SQLite efface le `-wal`, qui peut garder les dernières saisies.
            return if (size == 0L) Unreadable else read(path)
        }

        private fun read(path: String): CurrentData =
            try {
                when {
                    isNewerThanApp(path) -> Newer
                    isIntact(path) && holdsFarms(path) -> Sound
                    else -> Unreadable
                }
            } catch (_: SQLiteException) {
                Unreadable
            }

        /** Lève [SQLiteException] si l'en-tête d'une sauvegarde ne peut pas s'y lire. */
        private fun holdsFarms(path: String): Boolean = describe(path, appVersion = "", createdAt = Instant.DISTANT_PAST).farmCount >= 0
    }
}
