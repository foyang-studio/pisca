package tech.foyang.pisca.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.app.App
import tech.foyang.pisca.app.AppGraph
import tech.foyang.pisca.app.CrashRecorder
import tech.foyang.pisca.app.appStorage
import tech.foyang.pisca.app.crashRecorder
import tech.foyang.pisca.core.designsystem.resources.Res
import tech.foyang.pisca.core.designsystem.resources.app_name
import java.io.File

fun main() {
    val directory = dataDirectory()
    val crashRecorder = installCrashJournal(directory)
    // Un seul graphe par processus, créé hors de la composition et après le journal de plantage.
    val graph = AppGraph(appStorage(directory.absolutePath))
    application {
        Window(onCloseRequest = ::exitApplication, title = stringResource(Res.string.app_name)) {
            App(graph, crashRecorder)
        }
    }
}

/** Journal de plantage (ENF-4.2) dans le dossier de l'app de l'utilisatrice ; le gestionnaire précédent suit. */
private fun installCrashJournal(directory: File): CrashRecorder {
    val version = CrashRecorder::class.java.`package`?.implementationVersion ?: DEV_VERSION
    val recorder = crashRecorder(directory.absolutePath, version)
    val previous = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, error ->
        recorder.record(error)
        previous?.uncaughtException(thread, error)
    }
    return recorder
}

/** Le dossier de données de l'app : la base, l'apparence et le journal de plantage. */
private fun dataDirectory(): File {
    val base = System.getenv(APPDATA) ?: System.getProperty(USER_HOME)
    return File(base, APP_DIRECTORY).apply { mkdirs() }
}

private const val APPDATA = "APPDATA"
private const val USER_HOME = "user.home"
private const val APP_DIRECTORY = "Pisca"
private const val DEV_VERSION = "dev"
