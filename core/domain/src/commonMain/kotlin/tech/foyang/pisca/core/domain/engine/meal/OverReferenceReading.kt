package tech.foyang.pisca.core.domain.engine.meal

import tech.foyang.pisca.core.domain.engine.Missing

/** Ce que dit la règle A11 d'un bac : coupée, inconnue, ou lue. Inconnue n'est jamais « tout va bien » (CA-29.6). */
public sealed interface OverReferenceReading {
    /** L'éleveur a coupé la carte pour ce bac. */
    public data object Off : OverReferenceReading

    public data class Unknown(
        val missing: Set<Missing>,
    ) : OverReferenceReading

    public data class Known(
        val value: OverReference,
    ) : OverReferenceReading
}
