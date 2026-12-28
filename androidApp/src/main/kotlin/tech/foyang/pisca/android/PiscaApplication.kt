package tech.foyang.pisca.android

import android.app.Application
import android.content.pm.ApplicationInfo
import android.util.Log
import tech.foyang.pisca.app.AppGraph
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

    /**
     * Le graphe de l'app, un seul pour tout le processus : chaque activité recréée reprend celui-ci. Il se crée
     * à la première demande, donc après l'installation du journal de plantage.
     */
    val graph: AppGraph by lazy { AppGraph(storage) }

    private lateinit var storage: AppStorage

    override fun onCreate() {
        super.onCreate()
        runCatching { installCrashJournal() }
            .onFailure { Log.w(TAG, "Journal de plantage non installé", it) }
        // Trouver les dossiers de l'app touche le disque : c'est fait ici, avant la surveillance du fil principal.
        storage = appStorage(this)
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) watchMainThread()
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
