plugins {
    id("pisca.kmp.feature")
    id("pisca.kmp.web")
    id("io.github.takahirom.roborazzi")
}

compose.resources {
    packageOfResClass = "tech.foyang.pisca.feature.stocking.resources"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
        }
        jvmTest.dependencies {
            implementation(project(":core:testing"))
            implementation(project(":core:packs"))
            implementation(libs.roborazzi.compose.desktop)
            implementation(libs.compose.ui.test)
            implementation(libs.junit4)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
