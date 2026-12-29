package tech.foyang.pisca.core.domain.husbandry

/** Une écriture d'élevage refusée ; la transaction entière est annulée. */
public class HusbandryRefusedException(
    public val refusal: HusbandryRefusal,
) : IllegalArgumentException("Écriture refusée : $refusal")
