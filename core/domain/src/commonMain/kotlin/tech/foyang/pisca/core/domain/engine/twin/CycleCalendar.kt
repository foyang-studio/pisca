package tech.foyang.pisca.core.domain.engine.twin

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import tech.foyang.pisca.core.domain.engine.growth.GrowthModel
import kotlin.math.roundToInt

/**
 * Le calendrier du cycle (CA-12.3) : le jour du cycle compte les jours depuis la mise en charge (jour 0), comme les
 * courbes du pack. La date dite au poids cible est le jour le plus proche de celui que donne le modèle : c'est la
 * lecture d'une courbe continue, pas un seuil, et un plafond y ferait sauter un jour sur une erreur d'arrondi. Ce
 * jour-là, le poids prévu peut être encore un peu sous le poids visé : l'écran dit « vers le … » (ADR-006 §5).
 */
public object CycleCalendar {
    public fun cycleDay(
        stockedOn: LocalDate,
        today: LocalDate,
    ): Int {
        require(stockedOn <= today) { "mise en charge après le jour donné" }
        return stockedOn.daysUntil(today)
    }

    /** La date où le modèle atteint [targetG] ; `null` si la courbe n'y va pas. */
    public fun dateAtWeight(
        stockedOn: LocalDate,
        model: GrowthModel,
        targetG: Double,
    ): LocalDate? = model.dayFor(targetG)?.let { stockedOn.plus(it.roundToInt(), DateTimeUnit.DAY) }
}
