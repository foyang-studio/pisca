package tech.foyang.pisca.feature.settings

import tech.foyang.pisca.core.domain.tank.TankOverview

/**
 * La ferme d'un coup d'œil, en tête de Ma ferme : rien que ce qui est enregistré.
 *
 * @property name le nom de la ferme ; `null` s'il n'a pas été donné.
 * @property tanks ses bacs en service, avec leur lot.
 */
public data class FarmGlance(
    val name: String?,
    val tanks: List<TankOverview>,
) {
    val liters: Long get() = tanks.sumOf { it.tank.volumeLiters }

    val batches: Int get() = tanks.count { it.current != null }
}
