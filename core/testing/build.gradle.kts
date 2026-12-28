// Doublures partagées des tests (modules.md §2) : dépendance de test seulement, jamais de production.
plugins {
    id("pisca.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:domain"))
        }
        // Les tests d'écran tournent sur la JVM.
        jvmMain.dependencies {
            api(libs.compose.ui.test)
        }
    }
}
