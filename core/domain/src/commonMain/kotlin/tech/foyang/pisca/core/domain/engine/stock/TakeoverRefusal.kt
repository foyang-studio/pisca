package tech.foyang.pisca.core.domain.engine.stock

/**
 * Le refus d'une reprise en cours de cycle dont les totaux saisis d'un coup sont impossibles : plus de morts et
 * de vendus que de poissons au départ (PRD §4, G4.4). Il porte les nombres du calcul, que l'écran montre.
 */
public data class TakeoverRefusal(
    val stockedCount: Long,
    val deaths: Long,
    val sold: Long,
) {
    /** Le nombre de poissons sortis en trop : `morts + vendus − N0`, toujours positif dans un refus. */
    public val excess: Long get() = deaths + sold - stockedCount
}
