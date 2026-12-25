package tech.foyang.pisca.core.model.species

/** Les courbes de croissance du pack et celle qui s'applique par défaut (`growth.defaultCurve`). */
public data class GrowthParameters(
    val curves: List<GrowthCurve>,
    val defaultCurveId: String,
) {
    init {
        require(curves.any { it.id == defaultCurveId }) { "courbe par défaut absente : $defaultCurveId" }
    }

    public val defaultCurve: GrowthCurve get() = curve(defaultCurveId)

    public fun curve(id: String): GrowthCurve = curves.first { it.id == id }
}
