package tech.foyang.pisca.core.model

import tech.foyang.pisca.core.model.species.FeedingMode

/** Un bac de la ferme. Son volume est calculé une fois, à l'enregistrement, depuis sa forme. */
public data class Tank(
    val id: TankId,
    val farmId: FarmId,
    val name: String,
    val type: TankType,
    val shape: TankShape,
    val volumeLiters: Long,
    val feedingMode: FeedingMode,
)
