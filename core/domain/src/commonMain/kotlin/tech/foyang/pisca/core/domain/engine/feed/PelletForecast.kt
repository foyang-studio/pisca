package tech.foyang.pisca.core.domain.engine.feed

import kotlinx.datetime.LocalDate

/**
 * La prévision d'un granulé (CA-61.1, CA-61.2), en grammes entiers :
 * @param needG l'aliment prévu après aujourd'hui, jusqu'au bout du plan.
 * @param missingG ce qui manque au stock : `max(0, besoin − stock)`.
 * @param bags les sacs à acheter, `⌈manque / poids du sac⌉` (G6.3).
 * @param ruptureOn le premier jour que le stock ne couvre pas en entier ; null s'il couvre tout le plan.
 * @param orderBy la date limite de commande, `rupture − délai − marge` ; null sans rupture.
 * @param orderNow la date limite est aujourd'hui ou déjà passée : R2 se déclenche avec « commande aujourd'hui ».
 */
public data class PelletForecast(
    val pelletMm: String,
    val stockG: Long,
    val needG: Long,
    val missingG: Long,
    val bags: Long,
    val ruptureOn: LocalDate?,
    val orderBy: LocalDate?,
    val orderNow: Boolean,
)
