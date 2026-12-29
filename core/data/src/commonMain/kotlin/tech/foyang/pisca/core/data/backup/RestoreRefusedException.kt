package tech.foyang.pisca.core.data.backup

/** Une restauration refusée ; rien n'a changé sur l'appareil. */
public class RestoreRefusedException(
    public val refusal: RestoreRefusal,
) : IllegalArgumentException("Restauration refusée : $refusal")
