package tech.foyang.pisca.core.data.backup

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.time.Instant

/**
 * Ce qu'un fichier de sauvegarde dit de lui-même, lisible sans ouvrir ses données, même chiffrées. Donc aucun nom de ferme.
 *
 * @param schema le schéma de la base sauvegardée : une app plus ancienne refuse le fichier (CA-41.2).
 * @param farmCount les fermes du fichier, sans celles qui ont été supprimées ; de même pour [batchCount], ses lots.
 */
public data class BackupHeader(
    val schema: Int,
    val appVersion: String,
    val createdAt: Instant,
    val farmCount: Int,
    val batchCount: Int,
) {
    internal fun toJson(): String =
        buildJsonObject {
            put("format", BackupFormat.VERSION)
            put("schema", schema)
            put("app", appVersion)
            put("createdAt", createdAt.toEpochMilliseconds())
            put("encrypted", false)
            put("farms", farmCount)
            put("batches", batchCount)
        }.toString()
}
