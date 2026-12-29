package tech.foyang.pisca.core.model

import kotlin.jvm.JvmInline

/** Identifiant d'un lot (UUIDv7). */
@JvmInline
public value class BatchId private constructor(
    public val value: String,
) {
    public companion object {
        public fun new(): BatchId = BatchId(PiscaId.new().value)

        public fun of(value: String): BatchId = BatchId(PiscaId.of(value).value)
    }
}
