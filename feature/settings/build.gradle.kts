plugins {
    id("pisca.kmp.feature")
    id("pisca.kmp.web")
}

compose.resources {
    packageOfResClass = "tech.foyang.pisca.feature.settings.resources"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
        }
        jvmTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
