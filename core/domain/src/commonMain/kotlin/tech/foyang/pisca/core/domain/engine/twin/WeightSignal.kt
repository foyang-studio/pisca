package tech.foyang.pisca.core.domain.engine.twin

/** Ce que l'estimation du poids signale en plus du chiffre. */
public enum class WeightSignal {
    /**
     * La courbe du pack ne va pas jusque-là (jour après son dernier point, ou pesée au-dessus de ses poids) : le
     * poids est tenu au dernier connu, sans extrapolation, et la fourchette continue de s'élargir.
     */
    BeyondCurve,

    /**
     * Sous le premier point de la courbe (alevins plus petits que son départ) : le poids suit le taux de croissance
     * spécifique du premier segment jusqu'à rejoindre la courbe.
     */
    BelowCurveStart,

    /** La dernière pesée date de `sampling.reminderDays` jours ou plus (règle R10). La fourchette ne change pas. */
    StaleWeighing,
}
