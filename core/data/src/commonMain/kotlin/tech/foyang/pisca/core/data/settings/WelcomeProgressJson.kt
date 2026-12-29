package tech.foyang.pisca.core.data.settings

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.domain.welcome.WelcomeProgress
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode

/** Les clés sont écrites en dur : un renommage Kotlin ou R8 ne les change pas. */
internal fun WelcomeProgress.toJson(): String =
    buildJsonObject {
        put("farmName", farmName)
        put("countryCode", countryCode)
        put("speciesId", speciesId)
        put("cycleStarted", cycleStarted)
        put("measuringBoxGrams", measuringBoxGrams)
        putJsonArray("tanks") { tanks.forEach { tank -> addJsonObject { tank(tank) } } }
        put("step", step)
        put("tankIndex", tankIndex)
        put("revisitingTank", revisitingTank)
    }.toString()

/** `null` pour un texte qui n'est pas, ou plus, un accueil en cours : on repart alors du début. */
internal fun welcomeProgress(json: String): WelcomeProgress? =
    try {
        val fields = Json.parseToJsonElement(json).jsonObject
        WelcomeProgress(
            farmName = fields.text("farmName").orEmpty(),
            countryCode = fields.text("countryCode"),
            speciesId = fields.text("speciesId"),
            cycleStarted = fields.value("cycleStarted").boolean,
            measuringBoxGrams = fields.value("measuringBoxGrams").takeIf { it !is JsonNull }?.int,
            tanks = fields.getValue("tanks").jsonArray.map { it.jsonObject.tank() },
            step = fields.text("step"),
            tankIndex = fields.value("tankIndex").int,
            revisitingTank = fields.value("revisitingTank").boolean,
        )
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: IllegalStateException) {
        // Un booléen qui n'en est pas un.
        null
    } catch (_: NoSuchElementException) {
        null
    }

private fun JsonObjectBuilder.tank(tank: TankDraft) {
    put("name", tank.name)
    put("type", tank.type.code)
    put("feedingMode", tank.feedingMode.packId)
    putJsonObject("shape") {
        when (val shape = tank.shape) {
            is TankShape.Rectangular -> {
                put("lengthCm", shape.lengthCm)
                put("widthCm", shape.widthCm)
                put("waterDepthCm", shape.waterDepthCm)
            }

            is TankShape.Round -> {
                put("diameterCm", shape.diameterCm)
                put("waterDepthCm", shape.waterDepthCm)
            }

            is TankShape.Known -> {
                put("volumeLiters", shape.volumeLiters)
            }
        }
    }
}

private fun JsonObject.tank(): TankDraft {
    val shape = getValue("shape").jsonObject
    return TankDraft(
        name = value("name").content,
        type = TankType.of(value("type").content),
        shape =
            when {
                "volumeLiters" in shape -> TankShape.Known(shape.value("volumeLiters").long)
                "diameterCm" in shape -> TankShape.Round(shape.value("diameterCm").int, shape.value("waterDepthCm").int)
                else -> TankShape.Rectangular(shape.value("lengthCm").int, shape.value("widthCm").int, shape.value("waterDepthCm").int)
            },
        feedingMode = value("feedingMode").content.let { id -> FeedingMode.entries.first { it.packId == id } },
    )
}

private fun JsonObject.value(key: String): JsonPrimitive = getValue(key).jsonPrimitive

private fun JsonObject.text(key: String): String? = this[key]?.jsonPrimitive?.contentOrNull
