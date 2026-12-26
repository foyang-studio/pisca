package tech.foyang.pisca.core.packs.rules

import tech.foyang.pisca.core.model.feed.OverReferenceParameters
import tech.foyang.pisca.core.packs.InvalidPackException
import tech.foyang.pisca.core.packs.Pack
import tech.foyang.pisca.core.packs.PackType
import tech.foyang.pisca.core.packs.species.PackFields
import tech.foyang.pisca.core.packs.species.decimal
import tech.foyang.pisca.core.packs.species.objects

/** Lit, dans le pack de règles, les seuils de la règle A11 (quantité au-dessus de la référence, CA-20b.4). */
public object OverReferenceReader {
    private const val RULE = "A11"

    public fun read(pack: Pack): OverReferenceParameters {
        require(pack.type == PackType.Rule) { "${pack.id} n'est pas un pack de règles" }
        val fields = PackFields(pack.content)
        val rule = fields.objects("rules").firstOrNull { it.string("id") == RULE }
        val parameters =
            rule?.let {
                runCatching {
                    OverReferenceParameters(
                        overReferencePct = it.decimal("params.overReferencePct.value"),
                        consecutiveDays = it.int("params.consecutiveDays.value"),
                        windowDays = it.int("params.windowDays.value"),
                    )
                }
            }
        val errors = fields.errors + (rule?.errors?.map { "rules[$RULE].$it" } ?: listOf("rules : règle $RULE absente"))
        if (errors.isNotEmpty()) throw InvalidPackException(pack.id, errors)
        return requireNotNull(parameters).getOrElse { throw InvalidPackException(pack.id, listOf(it.message ?: "incohérent")) }
    }
}
