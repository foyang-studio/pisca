package tech.foyang.pisca.core.domain.stocking

/**
 * La charge prévue du bac à la récolte (CA-11.3), en kg/m³, contre le maximum conseillé par le pack, et le volume d'eau
 * qui la porterait. C'est un conseil : l'éleveur enregistre ce qu'il veut.
 */
public data class HarvestLoad(
    val kgPerM3: Double,
    val maxKgPerM3: Double,
    val recommendedM3: Double,
) {
    public val tooDense: Boolean get() = kgPerM3 > maxKgPerM3
}
