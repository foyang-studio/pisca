package tech.foyang.pisca.core.designsystem.water

import androidx.compose.runtime.Immutable

/** La forme d'un bac à dessiner, en centimètres. La hauteur est celle de l'eau : celle du bac n'est pas connue. */
@Immutable
public sealed interface TankOutline {
    public data class Round(
        val diameterCm: Int,
        val waterDepthCm: Int,
    ) : TankOutline

    public data class Rectangular(
        val lengthCm: Int,
        val widthCm: Int,
        val waterDepthCm: Int,
    ) : TankOutline

    /** Un bac saisi par son volume : le dessin est neutre, sans proportions inventées (ADR-016). */
    public data object Unknown : TankOutline

    /** Ce qu'on peut dessiner sans rien inventer : tant qu'une dimension manque, la forme reste inconnue. */
    public val known: TankOutline
        get() =
            when (this) {
                is Round -> if (diameterCm > 0 && waterDepthCm > 0) this else Unknown
                is Rectangular -> if (lengthCm > 0 && widthCm > 0 && waterDepthCm > 0) this else Unknown
                Unknown -> Unknown
            }
}
