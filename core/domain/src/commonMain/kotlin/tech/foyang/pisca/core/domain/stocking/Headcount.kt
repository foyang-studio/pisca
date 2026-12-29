package tech.foyang.pisca.core.domain.stocking

/** Comment l'éleveur dit combien il en reste aujourd'hui dans un lot déjà en cours (CA-10.6). */
public enum class Headcount {
    /** « Entre 150 et 200 ». */
    Approximate,

    /** Il connaît le nombre de départ : l'effectif s'en déduit. */
    FromStart,

    /** « Je ne sais pas ». */
    Unknown,
}
