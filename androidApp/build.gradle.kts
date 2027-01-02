plugins {
    id("pisca.android.application")
}

android {
    // Robolectric lit le manifeste, les thèmes et les ressources fusionnés de l'app.
    testOptions { unitTests { isIncludeAndroidResources = true } }
}

dependencies {
    implementation(project(":composeApp"))
    implementation(libs.androidx.activity.compose)

    // Test de recréation de l'activité, sur la JVM (Robolectric), avec le vrai stockage.
    // La migration d'une base de téléphone, ouverte par le chemin d'Android.
    testImplementation(project(":core:data"))
    testImplementation(libs.room3.runtime)
    testImplementation(libs.sqlite.bundled)
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.window.testing)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// Le paquet Android du pilote SQLite n'embarque que des bibliothèques pour téléphone ; les tests tournent sur
// la JVM du poste : ils prennent le paquet JVM de la même version, avec ses bibliothèques Windows et Linux.
configurations.matching { it.name.endsWith("UnitTestRuntimeClasspath") }.configureEach {
    resolutionStrategy.dependencySubstitution {
        substitute(module("androidx.sqlite:sqlite-bundled"))
            .using(module("androidx.sqlite:sqlite-bundled-jvm:${libs.versions.sqlite.get()}"))
    }
}
