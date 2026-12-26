package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.model.TankShape
import kotlin.math.PI
import kotlin.math.roundToLong

/** Le volume d'eau d'un bac et ses bornes (US-02). Fonctions pures. */
public object TankRules {
    /** Au-delà de 1 000 m³, la saisie est sûrement fausse (CA-02.4). */
    public const val MAX_VOLUME_LITERS: Long = 1_000_000

    private const val CM3_PER_LITER = 1_000.0
    private const val QUARTER = 4.0

    /** Le volume en litres, arrondi au litre ; l'arrondi au dixième de m³ est celui de l'affichage. */
    public fun liters(shape: TankShape): Long =
        when (shape) {
            is TankShape.Rectangular -> (shape.lengthCm.toDouble() * shape.widthCm * shape.waterDepthCm / CM3_PER_LITER).roundToLong()
            is TankShape.Round -> (PI * shape.diameterCm * shape.diameterCm / QUARTER * shape.waterDepthCm / CM3_PER_LITER).roundToLong()
            is TankShape.Known -> shape.volumeLiters
        }

    /** Les corrections à faire ; vide si le bac peut être enregistré. */
    public fun problems(
        name: String,
        shape: TankShape,
    ): List<TankProblem> =
        buildList {
            if (name.isBlank()) add(TankProblem.NameBlank)
            when (shape) {
                is TankShape.Rectangular -> {
                    if (shape.lengthCm <= 0) add(TankProblem.LengthNotPositive)
                    if (shape.widthCm <= 0) add(TankProblem.WidthNotPositive)
                    if (shape.waterDepthCm <= 0) add(TankProblem.WaterDepthNotPositive)
                }

                is TankShape.Round -> {
                    if (shape.diameterCm <= 0) add(TankProblem.DiameterNotPositive)
                    if (shape.waterDepthCm <= 0) add(TankProblem.WaterDepthNotPositive)
                }

                is TankShape.Known -> {
                    if (shape.volumeLiters <= 0) add(TankProblem.VolumeNotPositive)
                }
            }
            val dimensionsOk = none { it != TankProblem.NameBlank }
            if (dimensionsOk) {
                val liters = liters(shape)
                if (liters <= 0) add(TankProblem.VolumeNotPositive)
                if (liters > MAX_VOLUME_LITERS) add(TankProblem.VolumeTooLarge)
            }
        }
}
