package tech.foyang.pisca.core.ui.format

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.water_volume
import tech.foyang.pisca.core.ui.resources.water_volume_liters

/** Le volume d'un bac : en m³ arrondi au dixième, et en litres ; en litres seuls sous 0,1 m³ (CA-02.1). */
@Composable
public fun waterVolume(liters: Long): String {
    if (liters < LITERS_PER_TENTH) return waterLiters(liters)
    val tenthsOfCubicMeter = (liters + LITERS_PER_TENTH / 2) / LITERS_PER_TENTH
    return stringResource(Res.string.water_volume, PiscaNumbers.decimal(tenthsOfCubicMeter, 1), PiscaNumbers.group(liters))
}

/** Le même volume en litres seuls, là où la place manque. */
@Composable
public fun waterLiters(liters: Long): String = stringResource(Res.string.water_volume_liters, PiscaNumbers.group(liters))

private const val LITERS_PER_TENTH = 100L
