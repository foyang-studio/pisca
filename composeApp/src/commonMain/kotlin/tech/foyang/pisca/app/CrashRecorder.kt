package tech.foyang.pisca.app

import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import tech.foyang.pisca.core.data.crash.CrashJournal
import tech.foyang.pisca.core.domain.FarmClock
import kotlin.concurrent.Volatile

/**
 * Le lien entre le gestionnaire d'exceptions de la plateforme et le journal de plantage (ENF-4.2).
 * L'assemblage tient l'écran ouvert à jour ; la plateforme appelle [record] avant de laisser mourir
 * le processus. Le journal vit dans `<directory>/crash.db`. Le construire ne lève jamais.
 */
public class CrashRecorder(
    directory: String,
    private val appVersion: String,
    clock: FarmClock,
    driver: () -> SQLiteDriver = ::BundledSQLiteDriver,
) {
    // Le pilote natif n'est chargé qu'au premier plantage : sa construction ne peut pas empêcher
    // l'app de démarrer, et son échec reste attaché au plantage rapporté.
    private val journal by lazy { CrashJournal(driver(), "$directory/$FILE_NAME", clock) }

    @Volatile
    public var screen: String? = null

    /**
     * N'échoue jamais : un journal illisible ne doit pas masquer le plantage d'origine. Son échec est
     * attaché au plantage, que la plateforme rapporte ensuite.
     */
    public fun record(error: Throwable) {
        runCatching { journal.record(appVersion, screen, error) }.onFailure { error.addSuppressed(it) }
    }

    internal companion object {
        const val FILE_NAME = "crash.db"
    }
}
