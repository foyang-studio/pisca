package tech.foyang.pisca.core.charts.growth

/** Les états de la courbe de croissance (composants.md §13) : chacun a sa preview et son image. */
public sealed interface GrowthChartState {
    /** Aucune donnée : ni pesée, ni courbe prévue. */
    public data object Empty : GrowthChartState

    /** Les séries n'ont pas pu être calculées ou lues. */
    public data object Failed : GrowthChartState

    /** Des séries à montrer, même partielles : une seule pesée, ou la courbe prévue sans pesée. */
    public data class Shown(
        val series: GrowthSeries,
    ) : GrowthChartState
}
