package tech.foyang.pisca.konsist

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Les textes des ressources Compose. Elles n'enlèvent pas l'échappement « \' » d'Android : la barre oblique
 * s'afficherait devant l'apostrophe. On écrit l'apostrophe typographique « ’ » (revue de la #25).
 */
class ResourceRulesTest {
    @Test
    fun `aucune apostrophe échappée dans les strings xml des ressources Compose`() {
        val files = stringsFiles()
        assertTrue(files.isNotEmpty(), "aucun strings.xml trouvé sous composeResources : la garde ne lit rien")
        val violations =
            files.flatMap { file ->
                file.readLines().mapIndexedNotNull { index, line ->
                    if (ESCAPED_APOSTROPHE in line) "${file.relativeTo(root).invariantSeparatorsPath}:${index + 1}" else null
                }
            }
        assertTrue(violations.isEmpty(), "apostrophe échappée (écrire « ’ ») : ${violations.joinToString()}")
    }

    private fun stringsFiles(): List<File> =
        root
            .walkTopDown()
            .onEnter { it == root || (it.name !in SKIPPED_DIRECTORIES && !it.name.startsWith(".")) }
            .filter { it.name == STRINGS && it.invariantSeparatorsPath.contains(COMPOSE_RESOURCES) }
            .toList()

    private val root: File =
        generateSequence(File(System.getProperty("user.dir")).absoluteFile) { it.parentFile }
            .first { File(it, SETTINGS).exists() }

    private companion object {
        const val ESCAPED_APOSTROPHE = "\\'"
        const val STRINGS = "strings.xml"
        const val COMPOSE_RESOURCES = "/composeResources/"
        const val SETTINGS = "settings.gradle.kts"
        val SKIPPED_DIRECTORIES = setOf("build", "node_modules")
    }
}
