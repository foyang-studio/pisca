package tech.foyang.pisca.core.domain.stocking

import kotlinx.datetime.LocalDate

/**
 * Ce que l'éleveur a écrit pour mettre un lot dans un bac (US-10, US-11). Une valeur `null` n'a pas été écrite : elle
 * reste absente, jamais remplacée par zéro ni par le modèle. Les montants sont en unités mineures de la devise de la ferme.
 *
 * Ce qui ne vaut que pour l'autre cas (les morts d'un lot neuf, par exemple) est gardé mais ignoré : changer de réponse
 * puis revenir ne perd rien.
 *
 * @property underWay vrai si le lot est déjà en cours, faux s'il commence.
 * @property headcount pour un lot en cours, comment son effectif d'aujourd'hui est connu.
 * @property soldTotal le montant total de ce qui est déjà vendu.
 */
public data class StockingEntry(
    val underWay: Boolean,
    val stockedOn: LocalDate? = null,
    val stockedCount: Long? = null,
    val stockedWeightG: Long? = null,
    val unitPrice: Long? = null,
    val targetWeightG: Long? = null,
    val headcount: Headcount = Headcount.Approximate,
    val low: Long? = null,
    val high: Long? = null,
    val meanWeightG: Long? = null,
    val deaths: Long? = null,
    val soldCount: Long? = null,
    val soldWeightG: Long? = null,
    val soldTotal: Long? = null,
    val feedBags: Long? = null,
    val bagPrice: Long? = null,
    val otherSpending: Long? = null,
)
