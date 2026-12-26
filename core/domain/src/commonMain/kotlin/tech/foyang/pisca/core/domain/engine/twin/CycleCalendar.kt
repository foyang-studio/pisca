package tech.foyang.pisca.core.domain.engine.twin

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlin.math.roundToInt

/**
 * Le calendrier du cycle (CA-12.3) : le jour du cycle compte les jours depuis la mise en charge (jour 0), comme les
 * courbes du pack. La date dite au poids cible est le jour le plus proche de celui que donne le modèle : c'est la
 * lecture d'une courbe continue, pas un seuil, et un plafond y ferait sauter un jour sur une erreur d'arrondi. Ce
 * jour-là, le poids prévu peut être encore un peu sous le poids visé : l'écran dit « vers le … » (ADR-006 §5).
 *
 * La date se lit sur [HeldCurve], comme le poids du jumeau et le plan d'aliment : des alevins pesés sous le départ
 * de la courbe y arrivent à la même date que celle que suit leur poids.
 */
public object CycleCalendar {
    public fun cycleDay(
        stockedOn: LocalDate,
        today: LocalDate,
    ): Int {
        require(stockedOn <= today) { "mise en charge après le jour donné" }
        return stockedOn.daysUntil(today)
    }

    /** La date où le poids lu sur [curve] atteint [targetG] ; `null` si la courbe n'y va pas. */
    public fun dateAtWeight(
        stockedOn: LocalDate,
        curve: HeldCurve,
        targetG: Double,
    ): LocalDate? = curve.dayFor(targetG)?.let { stockedOn.plus(it.roundToInt(), DateTimeUnit.DAY) }
}
