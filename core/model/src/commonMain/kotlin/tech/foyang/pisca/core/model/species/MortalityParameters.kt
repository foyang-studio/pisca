package tech.foyang.pisca.core.model.species

import tech.foyang.pisca.core.model.pack.PackValue

/** Taux journaliers de mortalité (`mortality`) : attendue sur le cycle, et non déclarée (ADR-006 §5). */
public data class MortalityParameters(
    val defaultDailyRate: PackValue<Double>,
    val undeclaredDailyRate: PackValue<Double>,
)
