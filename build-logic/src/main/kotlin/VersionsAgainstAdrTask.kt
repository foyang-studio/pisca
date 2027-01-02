import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Compare le catalogue de versions à l'ADR-001 (modules.md §5). Chaque version du catalogue
 * doit figurer, à l'identique, dans la ligne de l'ADR qui la décrit ; sinon le build échoue.
 */
abstract class VersionsAgainstAdrTask : DefaultTask() {
    @get:InputFile @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val catalog: RegularFileProperty

    @get:InputFile @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val adr: RegularFileProperty

    @get:InputFile @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val wrapper: RegularFileProperty

    @TaskAction
    fun verify() {
        val versions = catalog.get().asFile.readLines()
            .dropWhile { it.trim() != "[versions]" }.drop(1)
            .takeWhile { !it.startsWith("[") }
            .mapNotNull { Regex("""^([\w-]+)\s*=\s*"([^"]+)"""").find(it.trim())?.destructured }
            .associate { (k, v) -> k to v }
        val rows = adr.get().asFile.readLines().filter { it.startsWith("| ") }
        val errors = mutableListOf<String>()
        versions.forEach { (key, version) ->
            val label = ADR_LABELS[key]
            if (label == null) {
                errors += "$key = $version : aucune ligne de l'ADR-001 n'est associée à cette clé"
                return@forEach
            }
            val row = rows.firstOrNull { it.startsWith("| $label |") || it.startsWith("| $label ") }
            when {
                row == null -> errors += "$key : ligne « $label » absente de l'ADR-001"
                !Regex("""(^|[^\d.])${Regex.escape(version)}([^\d.]|$)""").containsMatchIn(row) ->
                    errors += "$key = $version, mais l'ADR-001 dit : ${row.take(140)}"
            }
        }
        val gradle = Regex("""gradle-([\d.]+)-bin""").find(wrapper.get().asFile.readText())?.groupValues?.get(1)
        val gradleRow = rows.firstOrNull { it.startsWith("| Gradle |") }
        if (gradle == null || gradleRow == null || !gradleRow.contains("**$gradle**")) {
            errors += "Gradle du wrapper ($gradle) différent de l'ADR-001"
        }
        if (errors.isNotEmpty()) {
            throw GradleException("Catalogue et ADR-001 divergent :\n- " + errors.joinToString("\n- "))
        }
        logger.lifecycle("Catalogue conforme à l'ADR-001 : ${versions.size} versions et Gradle $gradle")
    }

    private companion object {
        /** Clé du catalogue → libellé de la première colonne de la ligne de l'ADR-001. */
        val ADR_LABELS = mapOf(
            "kotlin" to "Kotlin (KGP, stdlib)",
            "compose-multiplatform" to "Compose Multiplatform",
            "agp" to "Android Gradle Plugin",
            "ksp" to "KSP",
            "room3" to "Base de données locale",
            "sqlite" to "Pilote SQLite",
            "datastore" to "Préférences",
            "okio" to "Fichier de sauvegarde",
            "navigation3" to "Navigation",
            "navigationevent" to "Retour du téléphone",
            "lifecycle" to "ViewModel et cycle de vie",
            "material3-adaptive" to "Mise en page adaptative",
            "koin" to "Injection de dépendances",
            "kotlinx-serialization" to "Sérialisation",
            "kotlinx-datetime" to "Dates",
            "kotlinx-coroutines" to "Concurrence",
            "turbine" to "Turbine",
            "roborazzi" to "Roborazzi",
            "kover" to "Kover",
            "spotless" to "Spotless + ktlint",
            "ktlint" to "Spotless + ktlint",
            "detekt" to "detekt",
            "konsist" to "Konsist",
            "activity-compose" to "Activity Compose",
            "robolectric" to "Robolectric",
            "androidx-test-core" to "AndroidX Test Core",
            "androidx-compose-ui-test" to "Compose UI Test (Android)",
            "androidx-window" to "AndroidX Window Testing",
            "junit4" to "JUnit 4",
            "vico" to "Graphiques",
        )
    }
}
