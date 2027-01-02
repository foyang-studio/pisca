package tech.foyang.pisca.feature.today

import tech.foyang.pisca.core.domain.today.FarmDay
import tech.foyang.pisca.core.model.Tank
import tech.foyang.pisca.core.model.TankId

/**
 * Ce que montre Aujourd'hui : la ferme, ses repas du jour et ses bacs, rien d'autre que ce qui est enregistré ou calculé (R8).
 *
 * @property loaded faux tant que la base n'est pas lue : l'écran ne dit alors rien des bacs.
 * @property farmName `null` si la ferme n'a pas de nom (CA-01.1).
 * @property unreadable la lecture a échoué : l'écran le dit et propose de réessayer.
 * @property day les repas du jour ; `null` tant qu'ils ne sont pas lus.
 * @property stocked les bacs qui ont un lot en cours : eux seuls montrent des silures (ADR-016).
 */
public data class TodayUiState(
    val loaded: Boolean = false,
    val farmName: String? = null,
    val tanks: List<Tank> = emptyList(),
    val stocked: Set<TankId> = emptySet(),
    val unreadable: Boolean = false,
    val day: FarmDay? = null,
    val entry: DayEntry = DayEntry(),
)
