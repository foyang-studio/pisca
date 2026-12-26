package tech.foyang.pisca.core.domain.engine.feed

/**
 * Le besoin d'aliment jusqu'à la récolte par les deux méthodes d'A §0.6, en grammes entiers : [byRationG], la somme
 * du plan jour par jour (méthode 1), et [byTargetFcrG], la production attendue fois l'indice cible du pack
 * (méthode 2). Le besoin s'affiche comme la fourchette [lowG] – [highG] des deux.
 *
 * [productionG] vaut `B_fin − B_début + B_morts`. [impliedFcr] est l'indice que la méthode 1 suppose, `null` sans
 * production. Sacs, rupture et date de commande restent sur la méthode 1 ([FeedForecaster]).
 */
public data class FeedNeed(
    val byRationG: Long,
    val byTargetFcrG: Long,
    val productionG: Long,
    val impliedFcr: Double?,
    val signals: Set<FeedNeedSignal>,
) {
    public val lowG: Long get() = minOf(byRationG, byTargetFcrG)
    public val highG: Long get() = maxOf(byRationG, byTargetFcrG)
}
