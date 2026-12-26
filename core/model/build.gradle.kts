plugins {
    id("pisca.kmp.library")
    id("pisca.kmp.web")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Les horaires de repas du pack sont des heures locales typées.
            api(libs.kotlinx.datetime)
        }
    }
}
