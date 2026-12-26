package tech.foyang.pisca.core.model

/**
 * La forme d'un bac et ses dimensions, en centimètres (CA-02.1), ou son volume connu (CA-02.2).
 * La hauteur est celle de l'eau, pas celle du bac.
 */
public sealed interface TankShape {
    public data class Rectangular(
        val lengthCm: Int,
        val widthCm: Int,
        val waterDepthCm: Int,
    ) : TankShape

    public data class Round(
        val diameterCm: Int,
        val waterDepthCm: Int,
    ) : TankShape

    public data class Known(
        val volumeLiters: Long,
    ) : TankShape
}
