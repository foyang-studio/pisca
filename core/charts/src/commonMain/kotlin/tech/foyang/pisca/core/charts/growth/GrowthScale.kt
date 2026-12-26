package tech.foyang.pisca.core.charts.growth

/**
 * L'échelle verticale de la courbe : un pas rond (50 g, 250 g, 500 g…) pour que les étiquettes se lisent, et un
 * haut d'axe qui contient la bande, les pesées et la limite de la table. Affichage seulement : rien du métier.
 */
internal class GrowthScale(
    val step: Double,
    val top: Double,
) {
    companion object {
        fun of(
            series: GrowthSeries,
            labels: Int,
        ): GrowthScale {
            val highest =
                listOfNotNull(
                    series.forecast.maxOfOrNull { it.grams.high },
                    series.weighings.maxOfOrNull { it.grams },
                    series.beyondTableLimit(),
                ).maxOrNull() ?: 0L
            val target = highest.coerceAtLeast(1L).toDouble() / labels.coerceAtLeast(1)
            val step = ROUND_STEPS.firstOrNull { it >= target } ?: (kotlin.math.ceil(target / LARGEST) * LARGEST)
            return GrowthScale(step = step, top = kotlin.math.ceil(highest / step).coerceAtLeast(1.0) * step)
        }

        /** Les pas ronds en grammes, du plus fin au plus large. */
        private val ROUND_STEPS =
            listOf(1.0, 2.0, 5.0, 10.0, 20.0, 25.0, 50.0, 100.0, 200.0, 250.0, 500.0, 1_000.0, 2_000.0, 2_500.0, 5_000.0)
        private const val LARGEST = 5_000.0
    }
}
