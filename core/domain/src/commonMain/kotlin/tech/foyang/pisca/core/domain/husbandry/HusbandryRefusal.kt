package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.domain.engine.stock.TakeoverRefusal

/** Pourquoi une écriture d'élevage est refusée. L'écran choisit le message ; rien n'est enregistré. */
public sealed interface HusbandryRefusal {
    /** Le bac n'existe pas dans cette ferme. */
    public data object UnknownTank : HusbandryRefusal

    /** Le lot n'existe pas dans cette ferme. */
    public data object UnknownBatch : HusbandryRefusal

    /** L'unité n'existe pas dans cette ferme. */
    public data object UnknownUnit : HusbandryRefusal

    /** L'événement visé n'existe pas dans ce lot, ou il est déjà annulé. */
    public data object UnknownEvent : HusbandryRefusal

    /** Le bac a un lot actif : il n'en reçoit pas un second (CA-11.2), et ne se retire pas (ADR-006 §1). */
    public data object TankOccupied : HusbandryRefusal

    /** Un lot clôturé a vécu dans ce bac : il s'archive, il ne se retire pas (ADR-006 §1). */
    public data object TankHasHistory : HusbandryRefusal

    /** Le bac est archivé : il se remet en service avant de recevoir ou de rouvrir un lot. */
    public data object TankArchived : HusbandryRefusal

    /** Le dernier bac en service ne s'archive pas : la ferme n'en aurait plus (CA-01.5). */
    public data object LastTank : HusbandryRefusal

    /** Le lot est clôturé : il se consulte, et se rouvre avant toute écriture (CA-13.2). */
    public data object BatchClosed : HusbandryRefusal

    /** Rien à rouvrir : le lot est actif. */
    public data object BatchNotClosed : HusbandryRefusal

    /** Une date après maintenant. */
    public data object InTheFuture : HusbandryRefusal

    /** Une date avant l'empoissonnement. */
    public data object BeforeStocking : HusbandryRefusal

    /** La méthode d'alimentation choisie n'a pas son pourcentage ou ses quantités (CA-29.1). */
    public data object IncompleteFeeding : HusbandryRefusal

    /** Rien à enregistrer : la quantité proposée est inconnue ou nulle, et l'éleveur n'en a pas saisi. */
    public data object NoQuantity : HusbandryRefusal

    /** Ce repas est déjà marqué (CA-21.4). */
    public data object MealAlreadyFed : HusbandryRefusal

    /** Plus de morts et de vendus que de poissons au départ (PRD §4). */
    public data class ImpossibleTakeover(
        val numbers: TakeoverRefusal,
    ) : HusbandryRefusal
}
