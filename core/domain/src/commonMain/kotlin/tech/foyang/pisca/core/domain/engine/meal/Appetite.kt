package tech.foyang.pisca.core.domain.engine.meal

/** L'appétit noté après un repas, en un geste (CA-22.1). */
public enum class Appetite {
    /** « Tout mangé vite ». */
    AteFast,

    /** « Reste d'aliment ». */
    Leftover,

    /** « N'a pas mangé » : l'eau ou la santé sont à vérifier (CA-22.3). */
    Refused,
}
