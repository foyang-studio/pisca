package tech.foyang.pisca.core.domain.today

/** Où en est un repas à l'heure de la ferme. Aucune durée n'entre dans ce choix : seules les heures de l'éleveur comptent. */
public enum class MealMoment {
    /** Donné. */
    Fed,

    /** « Pas encore noté » : le repas suivant est arrivé. L'éleveur a pu nourrir sans le dire à l'app. */
    Unrecorded,

    /** Son heure est passée, le repas suivant n'est pas arrivé. */
    Due,

    /** Son heure n'est pas venue. */
    Upcoming,
}
