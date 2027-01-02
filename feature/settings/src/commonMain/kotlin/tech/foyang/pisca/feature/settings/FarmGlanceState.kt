package tech.foyang.pisca.feature.settings

/**
 * @property farm la dernière ferme lue ; `null` si rien n'a pu l'être.
 * @property answered vrai dès que la première lecture a répondu, même par une panne. Avant, les rubriques ne se montrent pas :
 *   la ferme, en arrivant au-dessus d'elles, les déplacerait sous le doigt.
 */
public data class FarmGlanceState(
    val farm: FarmGlance? = null,
    val answered: Boolean = false,
)
