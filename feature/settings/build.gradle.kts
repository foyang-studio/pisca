plugins {
    id("pisca.kmp.feature")
    id("pisca.kmp.web")
    id("io.github.takahirom.roborazzi")
}

compose.resources {
    packageOfResClass = "tech.foyang.pisca.feature.settings.resources"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
            // Le retour du téléphone, d'une question de l'accueil à la précédente.
            implementation(libs.navigationevent.compose)
        }
        jvmTest.dependencies {
            implementation(project(":core:testing"))
            implementation(libs.roborazzi.compose.desktop)
            implementation(libs.compose.ui.test)
            implementation(libs.junit4)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
