package tech.foyang.pisca.core.packs.rules

import tech.foyang.pisca.core.model.feed.OrderTiming
import tech.foyang.pisca.core.packs.InvalidPackException
import tech.foyang.pisca.core.packs.Pack
import tech.foyang.pisca.core.packs.PackType
import tech.foyang.pisca.core.packs.species.PackFields
import tech.foyang.pisca.core.packs.species.objects

/** Lit, dans le pack de règles, le délai et la marge de la règle R2 (stock d'aliment bas, CA-61.2). */
public object OrderTimingReader {
    private const val RULE = "R2"

    public fun read(pack: Pack): OrderTiming {
        require(pack.type == PackType.Rule) { "${pack.id} n'est pas un pack de règles" }
        val fields = PackFields(pack.content)
        val rule = fields.objects("rules").firstOrNull { it.string("id") == RULE }
        val timing = rule?.let { runCatching { OrderTiming(it.int("params.supplierLeadDays.value"), it.int("params.safetyDays.value")) } }
        val errors = fields.errors + (rule?.errors?.map { "rules[$RULE].$it" } ?: listOf("rules : règle $RULE absente"))
        if (errors.isNotEmpty()) throw InvalidPackException(pack.id, errors)
        return requireNotNull(timing).getOrElse { throw InvalidPackException(pack.id, listOf(it.message ?: "incohérent")) }
    }
}
