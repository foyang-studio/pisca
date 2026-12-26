package tech.foyang.pisca.konsist

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.properties
import com.lemonappdev.konsist.api.ext.list.withNameMatching
import com.lemonappdev.konsist.api.verify.assertFalse
import kotlin.test.Test
import kotlin.test.assertTrue

/** Gardes outillées des règles de la méthode (docs/03-architecture/tests.md §2.4). */
class ArchitectureRulesTest {
    private val production = Konsist.scopeFromProduction()

    @Test
    fun `R3 - une feature n'importe jamais une autre feature`() {
        production.files
            .filter { it.packagee?.name?.startsWith("tech.foyang.pisca.feature.") == true }
            .assertFalse { file ->
                val own = file.packagee!!.name.removePrefix("tech.foyang.pisca.feature.").substringBefore('.')
                file.imports.any { import ->
                    import.name.startsWith("tech.foyang.pisca.feature.") &&
                        import.name.removePrefix("tech.foyang.pisca.feature.").substringBefore('.') != own
                }
            }
    }

    @Test
    fun `le domaine ignore Room, Compose et la couche de données`() {
        production.files
            .filter { it.packagee?.name?.startsWith("tech.foyang.pisca.core.domain") == true }
            .assertFalse { file ->
                file.imports.any {
                    it.name.startsWith("androidx.room3") ||
                        it.name.startsWith("androidx.compose") ||
                        it.name.startsWith("tech.foyang.pisca.core.data")
                }
            }
    }

    @Test
    fun `aucune donnée fictive hors des jeux de sources debug`() {
        // Une constante est recopiée par le compilateur : ni le dex ni mapping.txt n'en gardent le paquet. La garde de
        // l'APK (verifier-apk-release.sh) complète celle-ci pour ce que R8 voit.
        val fictional = Regex("tech\\.foyang\\.pisca\\.(.+\\.)?(demo|fake)(\\..+)?")
        production.files
            .filterNot { Regex("/src/(debug|[a-zA-Z]+Debug)/").containsMatchIn(it.path.replace('\\', '/')) }
            .assertFalse { file -> file.packagee?.name?.let(fictional::matches) == true }
    }

    @Test
    fun `Vico n'est importé que dans core charts`() {
        // ADR-001 : la bibliothèque de graphiques reste derrière core:charts, qui la remplacerait seul. Un écran
        // passe par GrowthChart et ses semblables, jamais par Vico.
        production.files
            .filterNot { it.packagee?.name?.startsWith("tech.foyang.pisca.core.charts") == true }
            .assertFalse { file -> file.imports.any { it.name.startsWith("com.patrykandpatrick.vico") } }
    }

    @Test
    fun `R1 - jamais de Double ni de Float pour un montant`() {
        val money = Regex("(?i).*(money|price|amount|cost|montant|prix).*")
        production.classes().properties().withNameMatching(money)
            .assertFalse { it.type?.name in setOf("Double", "Float") }
        production.functions().flatMap { it.parameters }.filter { money.matches(it.name) }
            .assertFalse { it.type.name in setOf("Double", "Float") }
    }

    @Test
    fun `R7 - les horloges du système ne sont lues que dans core platform`() {
        // Toutes les sources de temps du système, sur les trois plateformes : l'instant (Kotlin, Java,
        // Android), l'horloge monotone et celle du processus. core:platform les lit, le reste les reçoit
        // par injection (tests.md §2.4). Les commentaires sont retirés : un KDoc peut les nommer.
        val violations =
            production.files
                .filterNot { it.path.replace(BACKSLASH, "/").contains("/core/platform/src/") }
                .flatMap { file ->
                    val code = file.text.replace(BLOCK_COMMENT, "").replace(LINE_COMMENT, "")
                    SYSTEM_TIME.findAll(code).map { "${file.projectPath.replace(BACKSLASH, "/")} : ${it.value}" }.toList()
                }
        assertTrue(violations.isEmpty(), "R7 : une horloge du système lue hors de core:platform\n" + violations.joinToString("\n"))
    }

    @Test
    fun `R6 - ni runBlocking, ni GlobalScope, ni Thread sleep en production`() {
        production.files.assertFalse { file ->
            listOf("runBlocking", "GlobalScope", "Thread.sleep").any { file.text.contains(it) }
        }
    }

    @Test
    fun `R12 - au plus une classe, interface ou object public de premier niveau par fichier, hors sealed et leurs sous-types`() {
        val offenders =
            // Les tokens générés (tokens.py) suivent le découpage de leur générateur, une famille par fichier.
            // L'exemption tient au chemin, comme pour R4 : un en-tête « GÉNÉRÉ » se copie partout.
            production.files.filterNot { it.path.replace(BACKSLASH, "/").contains(GENERATED_TOKENS) }.mapNotNull { file ->
                val classes = file.classes(includeNested = false).filter { it.hasPublicOrDefaultModifier }
                val interfaces = file.interfaces(includeNested = false).filter { it.hasPublicOrDefaultModifier }
                val objects = file.objects(includeNested = false).filter { it.hasPublicOrDefaultModifier && !it.hasCompanionModifier }
                val sealed = (classes.filter { it.hasSealedModifier }.map { it.name } + interfaces.filter { it.hasSealedModifier }.map { it.name }).toSet()
                val concepts =
                    classes.filterNot { it.hasSealedModifier || it.parents().any { p -> p.name in sealed } }.map { it.name } +
                        interfaces.filterNot { it.hasSealedModifier }.map { it.name } +
                        objects.filterNot { it.parents().any { p -> p.name in sealed } }.map { it.name } +
                        sealed
                if (concepts.size > 1) "${file.path} : ${concepts.joinToString()}" else null
            }
        kotlin.test.assertTrue(offenders.isEmpty(), "Un fichier par concept (R12) :\n" + offenders.joinToString("\n"))
    }

    @Test
    fun `R10 - aucun littéral numérique dans core domain hors 0, 1 et 100, le reste vient d'un pack`() {
        val offenders =
            production.files
                .filter { it.packagee?.name?.let { name -> name == DOMAIN || name.startsWith("$DOMAIN.") } == true }
                .mapNotNull { file -> EngineLiterals.of(file.text).takeIf { it.isNotEmpty() }?.let { "${file.path} : ${it.joinToString()}" } }
        kotlin.test.assertTrue(offenders.isEmpty(), "Valeur en dur dans core:domain (R10) :\n" + offenders.joinToString("\n"))
    }

    @Test
    fun `chaque Route est associée à un écran dans l'assemblage`() {
        val routes = production.objects().filter { it.parentInterfaces().any { p -> p.name == "Route" } }.map { it.name }
        val app = production.files.single { it.name == "App" && it.path.replace(BACKSLASH, "/").contains("/composeApp/") }
        routes.forEach { route -> kotlin.test.assertTrue(app.text.contains("Route.$route ->"), "Route.$route sans écran") }
    }
}

private const val BACKSLASH = "\\"
private val BLOCK_COMMENT = Regex("""/\*[\s\S]*?\*/""")
private val LINE_COMMENT = Regex("""//[^\n]*""")

/**
 * Les lectures d'une horloge du système : `Clock.System` (Kotlin), `System.currentTimeMillis` et
 * `System.nanoTime`, `Instant.now()` et ses semblables de `java.time`, `Date()`, `TimeSource.Monotonic`,
 * `SystemClock` (Android), l'âge du processus (`getRuntimeMXBean`, `getStartUptimeMillis`) et
 * `performance.now()` (web).
 */
private val SYSTEM_TIME =
    Regex(
        """\bClock\.System\b|\bSystem\.(currentTimeMillis|nanoTime)\b""" +
            """|\b(Instant|LocalDate|LocalDateTime|LocalTime|ZonedDateTime|OffsetDateTime)\.now\(|\bDate\(\s*\)""" +
            """|\bTimeSource\.Monotonic\b|\bSystemClock\.|\bgetRuntimeMXBean\b|\bgetStartUptimeMillis\b|\bperformance\.now\b""",
    )

/** R10 couvre tout core:domain : moteurs, arrondis, et les calculs à venir (coûts, trésorerie). */
private const val DOMAIN = "tech.foyang.pisca.core.domain"
