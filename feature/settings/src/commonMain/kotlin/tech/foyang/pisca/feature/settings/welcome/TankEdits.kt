package tech.foyang.pisca.feature.settings.welcome

import tech.foyang.pisca.core.domain.tank.TankDraft

/** Les trois gestes sur les bacs du formulaire. */
public fun FarmFormViewModel.addTank(tank: TankDraft): Unit = changeTanks { it + tank }

public fun FarmFormViewModel.replaceTank(
    index: Int,
    tank: TankDraft,
): Unit = changeTanks { it.replaced(index, tank) }

public fun FarmFormViewModel.removeTank(index: Int): Unit = changeTanks { it.without(index) }

internal fun List<TankDraft>.replaced(
    index: Int,
    tank: TankDraft,
): List<TankDraft> = mapIndexed { i, old -> if (i == index) tank else old }

internal fun List<TankDraft>.without(index: Int): List<TankDraft> = filterIndexed { i, _ -> i != index }
