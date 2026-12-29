package tech.foyang.pisca.core.data.entity

/**
 * Les colonnes communes d'un événement (ADR-006 §2). [occurredAt] est l'heure du geste, en millisecondes UTC, et
 * [zoneId] le fuseau de la ferme à ce moment-là. [reversesId] : cet événement en annule un autre, dont il répète les valeurs.
 */
public data class EventMeta(
    val occurredAt: Long,
    val zoneId: String,
    val recordedAt: Long,
    val seq: Long,
    val deviceId: String,
    val source: String,
    val importBatchId: String?,
    val reversesId: String?,
)
