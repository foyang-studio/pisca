package tech.foyang.pisca.core.model

import kotlin.jvm.JvmInline

/** Identifiant d'un bac (UUIDv7). */
@JvmInline
public value class TankId private constructor(
    public val value: String,
) {
    public companion object {
        public fun new(): TankId = TankId(PiscaId.new().value)

        public fun of(value: String): TankId = TankId(PiscaId.of(value).value)
    }
}
