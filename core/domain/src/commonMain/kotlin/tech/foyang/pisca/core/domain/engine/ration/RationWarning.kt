package tech.foyang.pisca.core.domain.engine.ration

/** Ce que la ration signale en plus du chiffre (PRD, cas limites ; `ration.temperature`, `ration.above800g`). */
public enum class RationWarning {
    /** Au-dessus de `ration.temperature.alertAboveC` : ligne de la plus haute température, et alerte. */
    TemperatureAboveTable,

    /** À `ration.temperature.veryReducedAtOrBelowC` ou moins : « alimentation très réduite ». */
    VeryReducedFeeding,

    /**
     * Sous la plus basse température de la table FAO sans atteindre le seuil « très réduite » : valeur du bord,
     * « hors table ». Le pack réel n'a pas cet écart (16 °C est son bord et son seuil) ; un pack modifié peut l'avoir.
     */
    TemperatureBelowTable,

    /** Au-delà de `ration.above800g.clampAboveG` : plafond de la dernière classe, « hors table ». */
    WeightAboveTable,

    /** Sous la plus petite classe de la table FAO : valeur du bord, « hors table ». */
    WeightBelowTable,
}
