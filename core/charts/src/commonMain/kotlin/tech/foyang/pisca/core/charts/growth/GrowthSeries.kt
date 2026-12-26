package tech.foyang.pisca.core.charts.growth

/**
 * Ce que la courbe de croissance montre, déjà calculé par core:domain (R5) : le graphique ne calcule rien.
 *
 * @param forecast la courbe prévue (terrain ou optimale), triée par jour.
 * @param weighings les pesées réelles, triées par jour ; deux pesées du même jour restent dans l'ordre de saisie.
 * @param gapPercent l'écart de la dernière pesée à la courbe, en % arrondi (CA-12.4) ; négatif si le lot grossit
 *   moins vite que prévu, null sans pesée à comparer.
 * @param tableLimitGrams le dernier poids de la table de croissance (2 kg) : au-delà, la courbe est prolongée et
 *   marquée « hors table » (PRD §4). Null si la table ne borne rien.
 */
public data class GrowthSeries(
    val forecast: List<ForecastPoint>,
    val weighings: List<WeighingPoint>,
    val gapPercent: Int? = null,
    val tableLimitGrams: Long? = null,
)
