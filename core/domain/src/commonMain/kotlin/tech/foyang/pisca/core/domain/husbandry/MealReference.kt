package tech.foyang.pisca.core.domain.husbandry

/** La ration de référence d'un repas, figée quand il est donné : ses grammes et la version du pack qui l'a calculée (ADR-006 §2). */
public data class MealReference(
    val grams: Long,
    val packVersion: String,
) {
    init {
        require(grams >= 0) { "référence négative : $grams" }
    }
}
