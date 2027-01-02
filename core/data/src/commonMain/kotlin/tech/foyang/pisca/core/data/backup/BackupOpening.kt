package tech.foyang.pisca.core.data.backup

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import kotlin.time.Instant

/**
 * Ce que `BackupFormat.opening` a écrit, relu. Ce qui manque ou n'a pas de sens est vide ; un champ inconnu est ignoré.
 *
 * @property size la longueur de tout cela dans le fichier : les octets du premier fichier rangé suivent.
 */
internal class BackupOpening private constructor(
    val format: Long,
    val encrypted: Boolean,
    val header: BackupHeader?,
    val contents: List<BackupContent>,
    val size: Long,
) {
    companion object {
        private val NUMBERS = listOf("schema", "createdAt", "farms", "batches")

        /** D'après l'en-tête et la liste des fichiers, sans leurs longueurs. */
        fun of(
            header: ByteArray,
            manifest: ByteArray,
        ): BackupOpening {
            val json = parse(header) as? JsonObject
            return BackupOpening(
                format = json.number("format") ?: 0,
                encrypted = (json?.get("encrypted") as? JsonPrimitive)?.booleanOrNull == true,
                header = json?.let(::header),
                contents = (parse(manifest) as? JsonArray).orEmpty().mapNotNull(::content),
                size = BackupFormat.MAGIC.length + 2L * Int.SIZE_BYTES + header.size + manifest.size,
            )
        }

        private fun header(json: JsonObject): BackupHeader? {
            val numbers = NUMBERS.mapNotNull { json.number(it) }
            val app = json.text("app")
            if (numbers.size < NUMBERS.size || app == null) return null
            val (schema, createdAt, farms, batches) = numbers
            return BackupHeader(schema.toInt(), app, Instant.fromEpochMilliseconds(createdAt), farms.toInt(), batches.toInt())
        }

        private fun content(json: JsonElement): BackupContent? {
            val size = (json as? JsonObject).number("size")?.takeIf { it >= 0 }
            val name = (json as? JsonObject).text("name")
            return if (size == null || name == null) null else BackupContent(name, size)
        }

        private fun parse(bytes: ByteArray): JsonElement? =
            try {
                Json.parseToJsonElement(bytes.decodeToString())
            } catch (_: SerializationException) {
                null
            }

        private fun JsonObject?.number(key: String): Long? = (this?.get(key) as? JsonPrimitive)?.longOrNull

        private fun JsonObject?.text(key: String): String? = (this?.get(key) as? JsonPrimitive)?.contentOrNull
    }
}
