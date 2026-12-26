package tech.foyang.pisca.core.model.species

import tech.foyang.pisca.core.model.ExactDecimal
import tech.foyang.pisca.core.model.pack.PackValue

/** Taux journaliers de mortalité (`mortality`) : attendue sur le cycle, et non déclarée (ADR-006 §5). */
public data class MortalityParameters(
    val defaultDailyRate: PackValue<Double>,
    val undeclaredDailyRate: PackValue<ExactDecimal>,
) {
    init {
        require(defaultDailyRate.value in 0.0..1.0) { "mortality.defaultDailyRate hors de [0, 1] : ${defaultDailyRate.value}" }
        require(undeclaredDailyRate.value in ExactDecimal.ZERO..ExactDecimal.ONE) {
            "mortality.undeclaredDailyRate hors de [0, 1] : ${undeclaredDailyRate.value}"
        }
        // Au-delà, ⌈N × u × j⌉ pourrait déborder d'un Long au calcul : on le refuse au chargement (revue de la #27).
        require(undeclaredDailyRate.value.scale <= ExactDecimal.MAX_RATE_SCALE) {
            "mortality.undeclaredDailyRate : plus de ${ExactDecimal.MAX_RATE_SCALE} décimales"
        }
    }
}
