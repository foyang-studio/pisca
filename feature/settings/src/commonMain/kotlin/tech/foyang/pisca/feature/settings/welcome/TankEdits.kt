package tech.foyang.pisca.feature.settings.welcome

import tech.foyang.pisca.core.domain.tank.TankDraft
import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType

/** Les trois gestes sur les bacs du formulaire. */
public fun FarmFormViewModel.addTank(tank: TankDraft): Unit = changeTanks { it + tank }

public fun FarmFormViewModel.replaceTank(
    index: Int,
    tank: TankDraft,
): Unit = changeTanks { it.changed(index) { tank } }

public fun FarmFormViewModel.removeTank(index: Int): Unit = changeTanks { it.without(index) }

internal fun List<TankDraft>.changed(
    index: Int,
    change: (TankDraft) -> TankDraft,
): List<TankDraft> = mapIndexed { i, tank -> if (i == index) change(tank) else tank }

internal fun List<TankDraft>.without(index: Int): List<TankDraft> = filterIndexed { i, _ -> i != index }

/** Un bac neuf : une bâche rectangulaire à mesurer, repas à satiété (le défaut du pack). */
internal fun newTank(name: String): TankDraft = TankDraft(name = name, type = TankType.Tarp, shape = TankShape.Rectangular(0, 0, 0))
