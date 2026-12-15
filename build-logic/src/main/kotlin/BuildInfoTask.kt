import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

/**
 * Écrit `BuildInfo.kt` dans le paquet de l'assemblage : la version de l'application, prise une seule fois
 * dans gradle.properties (`pisca.versionName`), que lit l'écran d'ouverture.
 */
abstract class BuildInfoTask : DefaultTask() {
    @get:Input
    abstract val versionName: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val file = outputDirectory.get().file("tech/foyang/pisca/app/BuildInfo.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |// GÉNÉRÉ par BuildInfoTask (build-logic) depuis gradle.properties : ne pas modifier à la main.
            |package tech.foyang.pisca.app
            |
            |internal object BuildInfo {
            |    const val VERSION_NAME: String = "${versionName.get()}"
            |}
            |
            """.trimMargin(),
        )
    }
}
