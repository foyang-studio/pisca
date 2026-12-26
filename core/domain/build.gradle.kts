plugins {
    id("pisca.kmp.library")
    id("pisca.kmp.web")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(libs.kotlinx.datetime)
            api(libs.kotlinx.coroutines.core)
        }
        // Les golden tests des moteurs tournent sur le vrai SpeciesPack, lu par core:packs.
        jvmTest.dependencies {
            implementation(project(":core:packs"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
