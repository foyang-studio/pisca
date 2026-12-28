package tech.foyang.pisca.core.domain.engine.ration

/** La table de la ration calculée, au choix de l'éleveur (CA-29.1). */
public enum class RationTable {
    /** La table FAO, raccordée à la table de terrain de 550 à 900 g (ADR-012). La carte « au-dessus de la référence » compare à elle. */
    Blended,

    /** La table de terrain à tous les poids, ajustée à la température comme dans l'ADR-012. */
    Field,
    ;

    public companion object {
        /** Ce que l'app propose à qui n'a rien choisi (ADR-012, complément du 2026-12-28, écart G6.1). */
        public val Proposed: RationTable = Field
    }
}
