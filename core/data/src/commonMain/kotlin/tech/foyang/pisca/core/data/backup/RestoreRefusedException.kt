package tech.foyang.pisca.core.data.backup

/** Un fichier refusé à la restauration ; rien n'a changé sur l'appareil. */
public class RestoreRefusedException(
    public val refusal: RestoreRefusal,
) : IllegalArgumentException("Restauration refusée : $refusal")
