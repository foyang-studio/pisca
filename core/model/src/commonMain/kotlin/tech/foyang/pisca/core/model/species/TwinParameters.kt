package tech.foyang.pisca.core.model.species

import tech.foyang.pisca.core.model.pack.PackValue

/**
 * Ce que le jumeau du bac lit dans le pack pour estimer le poids moyen (ADR-006 §5, SpeciesPack 2.3.0) : les
 * fourchettes, la pesée incohérente (PRD §4), la pesée trop ancienne et le poids de vente visé (`harvest.defaultTargetWeightG`).
 */
public data class TwinParameters(
    /** `weighing.defaultSpreadPct` : demi-largeur sans les poids individuels, en %. */
    val defaultSpreadPct: PackValue<Double>,
    /** `weighing.sampleConfidenceZ` : z de l'intervalle ± z × écart-type / √n. */
    val sampleConfidenceZ: PackValue<Double>,
    /** `growth.driftPctPerDay` : élargissement par jour écoulé depuis la pesée, en %. */
    val driftPctPerDay: PackValue<Double>,
    /** `growth.curveOnlySpreadPct` : demi-largeur sans aucune pesée, en % (CA-10.3). */
    val curveOnlySpreadPct: PackValue<Double>,
    /** `weighing.implausibleGrowthFactor` : facteur de croissance qui rend une pesée « à vérifier ». */
    val implausibleGrowthFactor: PackValue<Double>,
    /** `weighing.implausibleWithinDays` : en combien de jours ce facteur est suspect. */
    val implausibleWithinDays: PackValue<Double>,
    /** `sampling.reminderDays` : au-delà, la pesée est trop ancienne (le délai de la règle R10, « Pesée oubliée »). */
    val weighingReminderDays: PackValue<Double>,
    /** `harvest.defaultTargetWeightG` : le poids de vente visé par défaut (CA-11.1). */
    val targetWeightG: PackValue<Double>,
) {
    init {
        require(defaultSpreadPct.value >= 0 && driftPctPerDay.value >= 0 && curveOnlySpreadPct.value >= 0) {
            "weighing, growth : fourchettes positives ou nulles attendues"
        }
        require(sampleConfidenceZ.value > 0) { "weighing.sampleConfidenceZ positif attendu : ${sampleConfidenceZ.value}" }
        require(implausibleGrowthFactor.value > 1 && implausibleWithinDays.value > 0) {
            "weighing : facteur > 1 et durée positive attendus pour la pesée incohérente"
        }
        require(weighingReminderDays.value > 0) { "sampling.reminderDays positif attendu : ${weighingReminderDays.value}" }
        require(targetWeightG.value > 0) { "harvest.defaultTargetWeightG positif attendu : ${targetWeightG.value}" }
    }
}
