package tech.foyang.pisca.konsist

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Aucun travail remis à plus tard dans le code (ENF-9.3, Q11) : il se note au journal ou dans jalons.md. */
class TodoRulesTest {
    @Test
    fun `aucun marqueur de travail en attente dans le code ni les workflows`() {
        val files =
            root
                .walkTopDown()
                .onEnter { it.name !in SKIPPED_DIRECTORIES && (it == root || !it.name.startsWith(".") || it.name == WORKFLOWS) }
                .filter { it.extension in EXTENSIONS }
                .toList()
        assertTrue(files.any { it.extension == "yml" } && files.any { it.extension == "kts" }, "la garde ne lit plus tout le code")
        val found =
            files.flatMap { file ->
                file.readLines().mapIndexedNotNull { index, line ->
                    if (MARKER.containsMatchIn(line)) "${file.relativeTo(root).invariantSeparatorsPath}:${index + 1}" else null
                }
            }
        assertEquals(emptyList(), found, "travail en attente dans le code")
    }

    private val root: File =
        generateSequence(File(System.getProperty("user.dir")).absoluteFile) { it.parentFile }
            .first { File(it, "settings.gradle.kts").exists() }

    private companion object {
        // Écrits en deux morceaux : la garde se lit aussi elle-même.
        val MARKER = Regex("\\b(TO" + "DO|FIX" + "ME)\\b")
        val EXTENSIONS = setOf("kt", "kts", "yml", "py", "sh")
        val SKIPPED_DIRECTORIES = setOf("build", "node_modules")

        /** Un dossier caché appartient à un outil, sauf celui de la CI. */
        const val WORKFLOWS = ".github"
    }
}
