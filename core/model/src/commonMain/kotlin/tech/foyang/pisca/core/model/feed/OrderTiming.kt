package tech.foyang.pisca.core.model.feed

/**
 * Le calendrier d'une commande d'aliment (règle R2, CA-61.2) : `supplierLeadDays` jours de livraison et
 * `safetyDays` jours de marge. Les valeurs par défaut viennent du pack de règles ; le délai saisi pour un
 * fournisseur remplace le premier.
 */
public data class OrderTiming(
    val supplierLeadDays: Int,
    val safetyDays: Int,
) {
    init {
        require(supplierLeadDays >= 0 && safetyDays >= 0) { "R2 : délai et marge positifs ou nuls attendus" }
    }
}
