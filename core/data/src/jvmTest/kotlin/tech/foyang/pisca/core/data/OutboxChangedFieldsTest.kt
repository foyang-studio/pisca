package tech.foyang.pisca.core.data

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.CompleteWelcome
import tech.foyang.pisca.core.domain.welcome.FarmDraft
import tech.foyang.pisca.core.model.FarmId
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Chaque ligne d'outbox d'une entité dit ce qu'elle change (ADR-009 §1). Les noms attendus sont écrits ici en toutes
 * lettres : ce sont ceux du format, que le serveur lira.
 */
class OutboxChangedFieldsTest {
    private val base = TestBase()
    private val answers =
        FarmDraft(
            name = "Ferme Mbouda",
            countryCode = "CM",
            timeZone = "Africa/Douala",
            speciesId = "clarias-gariepinus",
            cycleStarted = false,
            measuringBoxGrams = null,
            tanks =
                listOf(
                    TankDraft("Bac 1", TankType.Tarp, TankShape.Known(4_000)),
                    TankDraft("Bac 2", TankType.Pond, TankShape.Known(9_000)),
                ),
        )

    private suspend fun lines(scope: String): List<Pair<String, JsonObject>> =
        base.db
            .outboxDao()
            .forScope(scope)
            .map { it.entityType to Json.parseToJsonElement(it.payload).jsonObject }

    private suspend fun lines(farmId: FarmId) = lines("farm:${farmId.value}")

    private fun JsonObject.changed() = getValue("changedFields").jsonArray.map { it.jsonPrimitive.content }

    private suspend fun saved(farmId: FarmId) =
        answers.copy(
            tanks =
                base.tanks.tanks(farmId).map {
                    TankDraft(it.name, it.type, it.shape, it.feedingMode, it.id)
                },
        )

    @Test
    fun `une creation porte tous les champs`() =
        runTest {
            val farm = CompleteWelcome(base.setup)(answers)
            val (farmLine, tankLine) = lines(farm.id).map { it.second }
            assertEquals(
                listOf("farmId", "name", "countryCode", "timeZone", "speciesId", "cycleStarted", "measuringBoxGrams"),
                farmLine.changed(),
            )
            assertEquals(
                listOf(
                    "farmId",
                    "name",
                    "type",
                    "shape",
                    "lengthCm",
                    "widthCm",
                    "diameterCm",
                    "waterDepthCm",
                    "volumeLiters",
                    "feedingMode",
                ),
                tankLine.changed(),
            )
        }

    @Test
    fun `une correction d'un seul champ ne cite que lui, l'entite entiere restant dans la ligne`() =
        runTest {
            val farm = CompleteWelcome(base.setup)(answers)
            val sent = lines(farm.id).size
            base.correction.correct(farm.id, saved(farm.id).copy(measuringBoxGrams = 180))
            val written = lines(farm.id).drop(sent)
            // Le poids de la boîte est aussi celui d'une unité, créée avec lui.
            assertEquals(listOf("farm", "feeding_unit", "unit_weight_event"), written.map { it.first })
            val payload = written.first().second
            assertEquals(listOf("measuringBoxGrams"), payload.changed())
            assertEquals("Ferme Mbouda", payload.getValue("name").jsonPrimitive.content)
        }

    @Test
    fun `une correction de la ferme et de ses bacs cite les champs de chacun, un retrait ne cite que sa date`() =
        runTest {
            val farm = CompleteWelcome(base.setup)(answers)
            val sent = lines(farm.id).size
            val before = saved(farm.id)
            base.correction.correct(
                farm.id,
                before.copy(name = "Audrey", tanks = listOf(before.tanks[0].copy(shape = TankShape.Rectangular(400, 250, 100)))),
            )
            assertEquals(
                listOf(
                    "farm" to listOf("name"),
                    "tank" to listOf("shape", "lengthCm", "widthCm", "waterDepthCm", "volumeLiters"),
                    "tank" to listOf("deletedAt"),
                ),
                lines(farm.id).drop(sent).map { (type, payload) -> type to payload.changed() },
            )
        }

    @Test
    fun `un contact et son lien suivent la meme regle, un lien qui revit cite la date qu'il efface`() =
        runTest {
            val farm = base.farms.create("Ferme A", "CM", "Africa/Douala")
            val party = base.parties.add(farm.id, "Mama Ngo", null)
            assertEquals(listOf("id", "name", "phone"), lines("account").single().second.changed())
            base.exec("UPDATE party_farm SET deletedAt = 1")
            base.parties.link(party.id, farm.id)
            val links = lines(farm.id).filter { it.first == "party_farm" }.map { it.second.changed() }
            assertEquals(listOf(listOf("id", "partyId", "farmId"), listOf("deletedAt")), links)
        }

    @Test
    fun `toutes ces lignes sont a la version 2 du format, qui porte la liste`() =
        runTest {
            val farm = CompleteWelcome(base.setup)(answers)
            base.parties.add(farm.id, "Mama Ngo", null)
            val all = lines(farm.id) + lines("account")
            assertEquals(setOf("farm", "tank", "party_farm", "party"), all.map { it.first }.toSet())
            assertEquals(
                setOf("2"),
                all
                    .map {
                        it.second
                            .getValue("v")
                            .jsonPrimitive.content
                    }.toSet(),
            )
        }
}
