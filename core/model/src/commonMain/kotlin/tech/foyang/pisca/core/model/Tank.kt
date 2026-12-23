package tech.foyang.pisca.core.model

/** Un bac de la ferme. Son volume est calculé une fois, à l'enregistrement, depuis sa forme. */
public data class Tank(
    val id: TankId,
    val farmId: FarmId,
    val name: String,
    val kind: TankKind,
    val shape: TankShape,
    val volumeLiters: Long,
)
