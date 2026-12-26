package tech.foyang.pisca.core.ui.format

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.water_volume

/** Le volume d'un bac : en m³ arrondi au dixième, et en litres (CA-02.1). */
@Composable
public fun waterVolume(liters: Long): String {
    val tenthsOfCubicMeter = (liters + LITERS_PER_TENTH / 2) / LITERS_PER_TENTH
    return stringResource(Res.string.water_volume, PiscaNumbers.decimal(tenthsOfCubicMeter, 1), PiscaNumbers.group(liters))
}

private const val LITERS_PER_TENTH = 100L
