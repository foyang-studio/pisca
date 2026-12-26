package tech.foyang.pisca.core.domain.husbandry

/**
 * La reprise d'un lot en cours de cycle (US-10) : l'en-tête et les totaux connus. Chacun devient un événement
 * d'ouverture (`source = reprise`, CA-10.4), visible et corrigeable.
 *
 * @property deaths les morts connus ; 0 : aucun.
 * @property sale les poissons déjà vendus, en pièces ou en kg.
 * @property meanWeightG le poids moyen estimé aujourd'hui.
 * @property stock l'effectif d'aujourd'hui, approximatif ou inconnu (CA-10.6) ; `null` : il se déduit du départ.
 * @property costs l'aliment déjà acheté et les autres dépenses.
 */
public data class Takeover(
    val batch: BatchDraft,
    val deaths: Long = 0,
    val sale: HusbandryEntry.Sale? = null,
    val meanWeightG: Long? = null,
    val stock: HusbandryEntry.StockDeclared? = null,
    val costs: HusbandryEntry.OpeningCosts? = null,
)
