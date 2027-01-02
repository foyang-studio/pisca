plugins {
    id("pisca.kmp.compose")
    id("io.github.takahirom.roborazzi")
}

compose.resources {
    packageOfResClass = "tech.foyang.pisca.app.resources"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:domain"))
            implementation(project(":core:data"))
            implementation(project(":core:packs"))
            implementation(project(":core:platform"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:ui"))
            implementation(project(":feature:bacs"))
            implementation(project(":feature:help"))
            implementation(project(":feature:settings"))
            implementation(project(":feature:stocking"))
            implementation(project(":feature:today"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.navigation3.ui)
            implementation(libs.material3.adaptive)
            implementation(libs.sqlite.bundled)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
        }
        jvmTest.dependencies {
            implementation(project(":core:testing"))
            implementation(libs.koin.test)
            implementation(libs.roborazzi.compose.desktop)
            implementation(libs.navigationevent.compose)
        }
    }
}

// La version de l'application, écrite une fois (gradle.properties) et lue ici par l'écran d'ouverture.
val generateBuildInfo =
    tasks.register<BuildInfoTask>("generateBuildInfo") {
        versionName = providers.gradleProperty("pisca.versionName")
        outputDirectory = layout.buildDirectory.dir("generated/buildInfo/commonMain/kotlin")
    }
kotlin.sourceSets.commonMain {
    kotlin.srcDir(generateBuildInfo)
}
