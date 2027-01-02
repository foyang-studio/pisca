package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.model.Tank

/** Un bac en service et son lot en cours ; [current] est `null` quand il n'en a pas. */
public data class TankOverview(
    val tank: Tank,
    val current: CurrentBatch?,
)
