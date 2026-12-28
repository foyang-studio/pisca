// Module de tests JVM seulement (gardes Konsist).
plugins {
    id("org.jetbrains.kotlin.jvm")
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(libs.konsist)
}

tasks.withType<Test>().configureEach {
    // Les gardes lisent le dépôt lui-même : tout fichier qu'elles lisent est une entrée, sinon Gradle rend l'ancien résultat
    // sans les rejouer (un marqueur ajouté seul dans ci.yml passait ainsi).
    inputs.files(rootProject.fileTree(rootProject.projectDir) {
        include("**/*.kt", "**/*.kts", "**/*.yml", "**/*.py", "**/*.sh", "**/src/**/*.xml")
        exclude("**/build/**", "**/node_modules/**", "**/.*/**")
    }).withPropertyName("sources").withPathSensitivity(PathSensitivity.RELATIVE)
    // Un dossier caché appartient à un outil, sauf celui de la CI.
    inputs.dir(rootProject.layout.projectDirectory.dir(".github")).withPropertyName("ci").withPathSensitivity(PathSensitivity.RELATIVE)
}
