package tech.foyang.pisca.android

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.pm.PackageInfoCompat
import tech.foyang.pisca.R
import tech.foyang.pisca.app.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Le thème de démarrage a servi de splash système ; l'écran Compose prend le relais (ADR-004).
        setTheme(R.style.Theme_Pisca)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Retirée sans animation de sortie : la première image Compose est la même.
            splashScreen.setOnExitAnimationListener { view -> view.remove() }
        }
        val app = application as PiscaApplication
        setContent { App(app.graph, app.crashRecorder, versionCode().toString(), ::showBarsOn) }
    }

    private fun versionCode(): Long = PackageInfoCompat.getLongVersionCode(packageManager.getPackageInfo(packageName, 0))

    /** L'heure et la batterie, toujours claires : elles sont sur l'eau. La barre de navigation suit le thème de l'app. */
    private fun showBarsOn(dark: Boolean) {
        val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT), navigationBarStyle = style)
    }
}
