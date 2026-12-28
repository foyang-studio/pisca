package tech.foyang.pisca.konsist

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Gardes de la base multi-fermes (ADR-015 §1, tests.md §2.4). Elles lisent le texte des sources : la
 * garde des requêtes est lexicale (`farmId = :farmId OR …` la trompe). C'est le test de comportement
 * à deux fermes, `FarmIsolationTest`, qui prouve l'isolation ; la dernière garde l'oblige à appeler
 * toute lecture nouvelle.
 */
class DataRulesTest {
    private val production = Konsist.scopeFromProduction()
    private val entities = production.classes().filter { it.hasAnnotationWithName("Entity") }
    private val daoFunctions = production.interfaces().filter { it.hasAnnotationWithName("Dao") }.flatMap { dao -> dao.functions().map { dao.name to it } }

    @Test
    fun `chaque table a farmId, sauf les exceptions justifiées`() {
        val tables = entities.map { tableName(it.text) to it.text.contains(FARM_ID_PROPERTY) }
        assertTrue(tables.isNotEmpty(), "aucune entité trouvée : la garde ne lit plus rien")
        val missing = tables.filter { (table, hasFarm) -> !hasFarm && table !in WITHOUT_FARM_ID }.map { it.first }
        assertEquals(emptyList(), missing, "tables sans farmId, hors des exceptions de l'ADR-015 §1")
    }

    @Test
    fun `aucune lecture ni écriture ne bloque le fil qui l'appelle - un DAO est suspend ou rend un Flow (Q5)`() {
        assertTrue(daoFunctions.isNotEmpty(), "aucun DAO trouvé : la garde ne lit plus rien")
        val blocking = daoFunctions.filterNot { (_, f) -> f.hasSuspendModifier || f.returnType?.name?.startsWith("Flow<") == true }
        assertEquals(emptyList(), blocking.map { label(it) }, "fonctions de DAO bloquantes")
    }

    @Test
    fun `aucune requête brute`() {
        assertEquals(emptyList(), daoFunctions.filter { (_, f) -> f.hasAnnotationWithName("RawQuery") }.map { label(it) })
    }

    @Test
    fun `chaque requête qui cite une table de ferme filtre sur farmId = farmId`() {
        val farmTables = entities.filter { it.text.contains(FARM_ID_PROPERTY) }.map { tableName(it.text) }
        assertTrue("farm" in farmTables && "party_farm" in farmTables, "tables de ferme non reconnues : $farmTables")
        val queries = daoFunctions.filter { (_, f) -> f.hasAnnotationWithName("Query") }
        assertTrue(queries.size >= MIN_QUERIES, "trop peu de requêtes lues : ${queries.size}")
        val leaks =
            queries.filter { entry ->
                val (_, function) = entry
                val sql = sql(entry)
                val cites = farmTables.any { Regex("""\b$it\b""").containsMatchIn(sql) }
                cites && label(entry) !in EXEMPT &&
                    (!FARM_FILTER.containsMatchIn(sql) || function.parameters.none { it.name == "farmId" })
            }
        assertEquals(emptyList(), leaks.map { label(it) }, "requêtes sans filtre farmId = :farmId")
    }

    @Test
    fun `chaque lecture qui prend farmId est appelée par le test à deux fermes`() {
        val isolation =
            Konsist.scopeFromTest().files.singleOrNull { it.name == "FarmIsolationTest" }
                ?: fail("FarmIsolationTest introuvable")
        val reads =
            daoFunctions.filter { entry ->
                val (_, function) = entry
                function.hasAnnotationWithName("Query") &&
                    function.parameters.any { it.name == "farmId" } &&
                    sql(entry).trimStart().startsWith("SELECT", ignoreCase = true)
            }
        assertTrue(reads.isNotEmpty(), "aucune lecture par ferme trouvée")
        val uncovered = reads.filterNot { (_, function) -> isolation.text.contains(".${function.name}(") }
        assertEquals(emptyList(), uncovered.map { label(it) }, "lectures absentes de FarmIsolationTest")
    }

    @Test
    fun `un contact ne se lit qu'à travers party_farm, filtré sur la ferme`() {
        val leaks =
            daoFunctions.filter { entry ->
                val (_, function) = entry
                if (!function.hasAnnotationWithName("Query") || label(entry) in PARTY_EXEMPT) return@filter false
                val sql = sql(entry)
                PARTY_TABLE.containsMatchIn(sql) &&
                    (!PARTY_FARM_TABLE.containsMatchIn(sql) || !FARM_FILTER.containsMatchIn(sql) || function.parameters.none { it.name == "farmId" })
            }
        assertEquals(emptyList(), leaks.map { label(it) }, "requêtes sur party hors de party_farm (ADR-015 §1)")
    }

    @Test
    fun `les écritures ne sont déclarées que dans les DAO d'écriture`() {
        val writes =
            daoFunctions.filter { entry ->
                val (_, function) = entry
                WRITE_ANNOTATIONS.any(function::hasAnnotationWithName) ||
                    (function.hasAnnotationWithName("Query") && WRITE_SQL.containsMatchIn(sql(entry)))
            }
        assertTrue(writes.size >= MIN_WRITES, "trop peu d'écritures lues : ${writes.size}")
        assertEquals(emptyList(), writes.filter { (dao, _) -> dao !in WRITE_DAOS }.map { label(it) }, "écritures hors des DAO d'écriture")
    }

    @Test
    fun `les DAO d'écriture ne sont joignables que par la porte d'écriture et la purge`() {
        val accessors = WRITE_DAOS.keys.associateWith { Regex("""\b${it.replaceFirstChar(Char::lowercase)}\(\)(?!\s*:)""") }
        val calls =
            production.files.flatMap { file ->
                accessors.filter { (_, call) -> call.containsMatchIn(file.text) }.map { (dao, _) -> dao to file }
            }
        assertTrue(calls.any { (dao, _) -> dao == "PurgeDao" }, "aucun appel de PurgeDao trouvé : la garde ne lit plus rien")
        val outside =
            calls.filterNot { (dao, file) ->
                val path = file.path.replace('\\', '/')
                if (dao in PURGE_DAOS) file.name == "RoomFarmPurge" else WRITE_PACKAGE in path
            }
        assertEquals(emptyList(), outside.map { (dao, file) -> "${file.name} → $dao" }, "écriture hors de LocalWriter.write")
    }

    /** ADR-006 §1 : un événement s'ajoute, se corrige par son inverse, et ne s'efface qu'avec sa ferme. */
    @Test
    fun `une table d'événements ne connaît que l'ajout, hors de la purge`() {
        val events = entities.filter { EVENT_TABLE.matches(tableName(it.text)) }
        assertTrue(events.size >= MIN_EVENT_TABLES, "trop peu de tables d'événements lues : ${events.size}")
        assertEquals(emptyList(), events.filterNot { "@Embedded val meta: EventMeta" in it.text }.map { it.name }, "événements sans colonnes communes")
        val names = events.map { it.name }
        val changes =
            daoFunctions.filter { entry ->
                val (dao, function) = entry
                if (dao in PURGE_DAOS) return@filter false
                val rewrites = listOf("Update", "Delete", "Upsert").any(function::hasAnnotationWithName)
                val touches = function.parameters.any { it.type.sourceType.removeSuffix("?") in names }
                val replaces = function.annotations.any { it.name == "Insert" && "onConflict" in it.text }
                val sql = if (function.hasAnnotationWithName("Query")) sql(entry) else ""
                (touches && (rewrites || replaces)) || (WRITE_SQL.containsMatchIn(sql) && EVENT_TABLE.containsMatchIn(sql))
            }
        assertEquals(emptyList(), changes.map { label(it) }, "un événement ne se modifie ni ne s'efface (ADR-006 §1)")
    }

    private fun label(entry: Pair<String, KoFunctionDeclaration>): String = "${entry.first}.${entry.second.name}"

    /** Le SQL d'un `@Query` : des littéraux seulement, concaténés par `+`. Tout autre forme est refusée. */
    private fun sql(entry: Pair<String, KoFunctionDeclaration>): String {
        val annotation = entry.second.annotations.first { it.name == "Query" }.text
        val body = annotation.substringAfter("(").substringBeforeLast(")").trim().removeSuffix(",")
        if (!LITERALS.matches(body)) fail("${label(entry)} : SQL hors littéral, interdit (ADR-015 §1)")
        return LITERAL.findAll(body).joinToString("") { it.groupValues[1] }
    }

    private fun tableName(text: String): String =
        Regex("""tableName\s*=\s*"(\w+)"""").find(text)?.groupValues?.get(1) ?: fail("entité sans tableName : ${text.take(80)}")

    private companion object {
        const val FARM_ID_PROPERTY = "val farmId:"
        const val MIN_QUERIES = 5
        val FARM_FILTER = Regex("""\b(\w+\.)?farmId\s*=\s*:farmId\b""")
        val LITERAL = Regex(""""((?:[^"\\]|\\.)*)"""")
        val LITERALS = Regex("""(\s*"(?:[^"\\]|\\.)*"\s*\+?)+\s*""")

        /** Tables sans farmId, et pourquoi (ADR-006 §2, ADR-015 §1). */
        val WITHOUT_FARM_ID =
            mapOf(
                "party" to "contacts partagés entre fermes ; vus à travers party_farm",
                "outbox" to "sa portée (farm:<id> ou account) remplace farmId",
                "local_sequence" to "compteur seq propre à l'appareil",
                "installation" to "deviceId propre à l'appareil",
            )

        /** Requêtes qui traversent les fermes, et pourquoi (ADR-015 §1). */
        val EXEMPT =
            mapOf(
                "FarmDao.farms" to "sélecteur de fermes",
                "PurgeDao.orphanParties" to "purge (ENF-7.6) : contacts liés à aucune ferme",
            )

        val PARTY_TABLE = Regex("""\bparty\b""")
        val PARTY_FARM_TABLE = Regex("""\bparty_farm\b""")

        /** Requêtes sur `party` qui ne passent pas par une ferme, et pourquoi (ADR-015 §1). */
        val PARTY_EXEMPT =
            mapOf(
                "PartyDao.party" to "par identifiant, pour vérifier un contact avant de le relier",
                "PurgeDao.orphanParties" to "purge (ENF-7.6) : contacts liés à aucune ferme",
                "PurgeDao.orphanPartyOutbox" to "purge (ENF-7.6) : opérations des contacts supprimés",
            )

        const val MIN_WRITES = 8
        const val MIN_EVENT_TABLES = 9
        val PURGE_DAOS = setOf("PurgeDao", "HusbandryPurgeDao")
        val EVENT_TABLE = Regex("""\b\w+_event\b""")
        val WRITE_ANNOTATIONS = listOf("Insert", "Update", "Delete", "Upsert")
        val WRITE_SQL = Regex("""^\s*(INSERT|UPDATE|DELETE|REPLACE)\b""", RegexOption.IGNORE_CASE)
        const val WRITE_PACKAGE = "/core/data/write/"

        /** Les seuls DAO qui écrivent, et qui les appelle (ADR-009 §1, ENF-7.6). */
        val WRITE_DAOS =
            mapOf(
                "FarmWriteDao" to "WriteScope",
                "PartyWriteDao" to "WriteScope",
                "TankWriteDao" to "WriteScope",
                "OutboxWriteDao" to "WriteScope.outbox",
                "DeviceDao" to "LocalWriter et WriteScope : deviceId et seq",
                "BatchWriteDao" to "WriteScope",
                "HusbandryWriteDao" to "WriteScope : des ajouts seulement",
                "PurgeDao" to "RoomFarmPurge, seul effacement physique",
                "HusbandryPurgeDao" to "RoomFarmPurge, la part de l'élevage",
            )
    }
}
