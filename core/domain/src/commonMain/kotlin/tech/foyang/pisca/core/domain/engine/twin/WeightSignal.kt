package tech.foyang.pisca.core.domain.engine.twin

/** Ce que l'estimation du poids signale en plus du chiffre. */
public enum class WeightSignal {
    /**
     * La courbe du pack ne va pas jusque-là (jour après son dernier point, ou pesée hors de ses poids) : le poids
     * est tenu au dernier connu, sans extrapolation, et la fourchette continue de s'élargir.
     */
    BeyondCurve,
}
