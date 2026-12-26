package tech.foyang.pisca.core.domain.engine.ration

/** La table de la ration calculée, au choix de l'éleveur (CA-29.1). */
public enum class RationTable {
    /** La table FAO, raccordée à la table de terrain de 550 à 900 g (ADR-012) : la proposition. */
    Blended,

    /** La table de terrain à tous les poids, ajustée à la température comme dans l'ADR-012. */
    Field,
}
