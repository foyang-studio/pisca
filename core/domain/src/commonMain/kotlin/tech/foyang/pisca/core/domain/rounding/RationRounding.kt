package tech.foyang.pisca.core.domain.rounding

import kotlin.math.floor

/**
 * Arrondi d'affichage d'une ration en boîtes (ADR-006 §4, CA-03.2) : la demi-boîte la plus proche, le demi vers
 * le haut. Le résultat est un nombre de **demi-boîtes**, entier, pour que l'écran n'ait aucun calcul à refaire :
 * 23 se lit « 11,5 boîtes ».
 */
public object RationRounding {
    private const val HALVES_PER_BOX = 2

    /** Le demi vers le haut : on ajoute un demi avant de prendre la partie entière. */
    private const val HALF_UP = 0.5

    public fun halfBoxes(
        grams: Double,
        boxG: Double,
    ): Long {
        require(boxG > 0) { "boîte de contenance positive attendue : $boxG" }
        require(grams >= 0) { "ration négative : $grams" }
        return floor(grams / boxG * HALVES_PER_BOX + HALF_UP).toLong()
    }
}
