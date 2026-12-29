plugins {
    id("pisca.kmp.room")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:domain"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.datastore.preferences.core)
            implementation(libs.okio)
        }
        jvmTest.dependencies {
            implementation(project(":core:testing"))
            // Le test de chaîne relit la base avec les moteurs, sur le vrai SpeciesPack.
            implementation(project(":core:packs"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
