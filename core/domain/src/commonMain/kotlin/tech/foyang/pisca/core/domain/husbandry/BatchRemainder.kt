package tech.foyang.pisca.core.domain.husbandry

/** Ce que l'éleveur dit du reste quand il clôture un lot (CA-13.1). Le code est la valeur enregistrée. */
public enum class BatchRemainder(
    public val code: String,
) {
    /** Tout est vendu. */
    SoldOut("sold_out"),

    /** Ce qui manque est perdu : morts, vols ou fuites non comptés. */
    Lost("lost"),
}
