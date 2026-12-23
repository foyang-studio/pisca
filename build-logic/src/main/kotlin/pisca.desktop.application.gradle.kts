// Point d'entrée desktop (Windows) : Compose Desktop, paquet MSI.
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
    id("pisca.quality")
}

kotlin {
    jvmToolchain(21)
}

compose.desktop {
    application {
        mainClass = "tech.foyang.pisca.desktop.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Msi)
            packageName = "Pisca"
            packageVersion = providers.gradleProperty("pisca.versionName").get()
            vendor = "Foyang Studio"
            // L'horloge de l'ouverture lit l'âge du processus (ManagementFactory, core:ui) : sans ce module,
            // l'image d'exécution réduite lève NoClassDefFoundError au premier écran.
            modules("java.management")
        }
    }
}
