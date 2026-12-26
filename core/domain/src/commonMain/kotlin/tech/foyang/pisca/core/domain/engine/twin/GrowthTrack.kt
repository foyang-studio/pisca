package tech.foyang.pisca.core.domain.engine.twin

/**
 * Ce que la courbe de croissance d'un lot montre (CA-12.4), calculé ici pour que l'écran n'ait rien à calculer
 * (R5). Le module des graphiques a ses propres types ; la couche de l'écran recopie ceux-ci champ par champ.
 *
 * @param forecast la courbe prévue, à ses points, avec la bande de `growth.curveOnlySpreadPct`.
 * @param weighings les pesées, triées par jour, dans l'ordre de saisie le même jour.
 * @param gapPercent l'écart de la dernière pesée à la courbe prévue, en % arrondi ; null sans pesée comparable.
 * @param tableLimitG le plus grand poids de la table de ration : au-delà, « hors table ».
 */
public data class GrowthTrack(
    val forecast: List<TrackPoint>,
    val weighings: List<TrackWeighing>,
    val gapPercent: Int?,
    val tableLimitG: Long,
)
