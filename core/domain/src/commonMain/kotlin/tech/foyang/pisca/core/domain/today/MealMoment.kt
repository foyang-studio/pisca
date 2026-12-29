package tech.foyang.pisca.core.domain.today

/** Où en est un repas à l'heure de la ferme. Aucune durée n'entre dans ce choix : seules les heures de l'éleveur comptent. */
public enum class MealMoment {
    /** Donné. */
    Fed,

    /** Son heure est passée, et celle du repas suivant aussi. */
    Late,

    /** Son heure est passée, celle du repas suivant non. */
    Due,

    /** Son heure n'est pas venue. */
    Upcoming,
}
