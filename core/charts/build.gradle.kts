// Graphiques de Pisca (composants.md §13). Seul module à connaître Vico (ADR-001, garde Konsist) :
// il reçoit des séries déjà calculées par core:domain et tire ses étiquettes des formateurs de core:ui.
plugins {
    id("pisca.kmp.compose")
    id("pisca.kmp.web")
    id("io.github.takahirom.roborazzi")
}

compose.resources {
    packageOfResClass = "tech.foyang.pisca.core.charts.resources"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:ui"))
            implementation(libs.vico.compose.m3)
        }
        jvmTest.dependencies {
            implementation(libs.roborazzi.compose.desktop)
            implementation(libs.compose.ui.test)
            implementation(libs.junit4)
        }
    }
}
