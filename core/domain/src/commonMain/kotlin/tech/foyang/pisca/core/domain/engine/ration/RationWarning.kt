package tech.foyang.pisca.core.domain.engine.ration

/** Ce que la ration signale en plus du chiffre (PRD, cas limites ; `ration.temperature`, `ration.above800g`). */
public enum class RationWarning {
    /** Au-dessus de `ration.temperature.alertAboveC` : ligne de la plus haute température, et alerte. */
    TemperatureAboveTable,

    /** À `ration.temperature.veryReducedAtOrBelowC` ou moins : « alimentation très réduite ». */
    VeryReducedFeeding,

    /** Au-delà de `ration.above800g.clampAboveG` : plafond de la dernière classe, « hors table ». */
    WeightAboveTable,

    /** Sous la plus petite classe de la table FAO : valeur du bord, « hors table ». */
    WeightBelowTable,
}
