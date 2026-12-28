package tech.foyang.pisca.core.data.write

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * La ligne d'outbox d'une entité créée ou corrigée (ADR-009 §1). Son `payload` porte l'entité entière, plus
 * `changedFields` : les champs que cette écriture change, tous à la création. En M6, un champ non cité ne remplace pas la
 * correction plus récente d'un autre appareil. Un champ cité mais absent du `payload` est vidé.
 *
 * Les noms sont les clés du JSON, écrites en dur dans chaque `payload` : un renommage Kotlin ou R8 ne les change pas.
 *
 * @param before le `payload` de l'entité avant l'écriture ; `null` à la création.
 */
internal suspend fun WriteScope.upsertOutbox(
    scope: OutboxScope,
    entityType: String,
    entityId: String,
    before: JsonObject?,
    after: JsonObject,
) {
    val fields = (before.orEmpty().keys + after.keys) - ENVELOPE
    val changed = fields.filter { before == null || before[it] != after[it] }
    check(changed.isNotEmpty()) { "Correction sans champ changé : $entityType" }
    outbox(
        scope = scope,
        entityType = entityType,
        entityId = entityId,
        kind = OutboxKind.UpsertEntity,
        payload = JsonObject(after + (CHANGED_FIELDS to JsonArray(changed.map(::JsonPrimitive)))),
    )
}

/** La version du `payload` des entités : 2 depuis `changedFields`, que la version 1 n'avait pas. */
internal const val ENTITY_PAYLOAD_VERSION: Int = 2

private const val CHANGED_FIELDS = "changedFields"

/** Ce qui décrit la ligne, pas l'entité. */
private val ENVELOPE = setOf("v", "seq")
