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
        showBarsOn(dark = true)
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Retirée sans animation de sortie : la première image Compose est la même.
            splashScreen.setOnExitAnimationListener { view -> view.remove() }
        }
        val app = application as PiscaApplication
        setContent { App(app.graph, app.crashRecorder, versionCode().toString(), ::showBarsOn) }
    }

    private fun versionCode(): Long = PackageInfoCompat.getLongVersionCode(packageManager.getPackageInfo(packageName, 0))

    /**
     * L'heure et la batterie sont toujours sur l'eau, sombre dans les deux thèmes : toujours claires. Les boutons de
     * navigation, eux, sont clairs sur un fond sombre (toute l'ouverture, l'app en sombre) et sombres sur un fond clair.
     * Jamais `SystemBarStyle.auto` : avec trois boutons, il fait poser au système un voile blanc sur leur barre. Avant
     * Android 8, les boutons sont toujours blancs : seul leur fond s'assombrit.
     */
    private fun showBarsOn(dark: Boolean) {
        val water = SystemBarStyle.dark(Color.TRANSPARENT)
        val navigation = if (dark) water else SystemBarStyle.light(Color.TRANSPARENT, getColor(R.color.navigation_scrim))
        enableEdgeToEdge(statusBarStyle = water, navigationBarStyle = navigation)
    }
}
