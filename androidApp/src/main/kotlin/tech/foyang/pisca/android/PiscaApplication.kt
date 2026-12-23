package tech.foyang.pisca.android

import android.app.Application
import android.util.Log
import tech.foyang.pisca.app.AppStorage
import tech.foyang.pisca.app.CrashRecorder
import tech.foyang.pisca.app.appStorage
import tech.foyang.pisca.app.crashRecorder

/**
 * Installe le journal de plantage avant tout écran (ENF-4.2) ; le gestionnaire précédent suit. Son
 * installation ne peut pas empêcher l'app de démarrer : en cas d'échec, l'app démarre sans journal.
 */
class PiscaApplication : Application() {
    var crashRecorder: CrashRecorder? = null
        private set

    /** Les données de l'app ; la base ne s'ouvre qu'à la première demande. */
    val storage: AppStorage by lazy { appStorage(this) }

    override fun onCreate() {
        super.onCreate()
        runCatching { installCrashJournal() }
            .onFailure { Log.w(TAG, "Journal de plantage non installé", it) }
    }

    private fun installCrashJournal() {
        val version = packageManager.getPackageInfo(packageName, 0).versionName ?: UNKNOWN_VERSION
        val recorder = crashRecorder(filesDir.absolutePath, version)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            recorder.record(error)
            previous?.uncaughtException(thread, error)
        }
        crashRecorder = recorder
    }

    private companion object {
        const val UNKNOWN_VERSION = "inconnue"
        const val TAG = "Pisca"
    }
}
