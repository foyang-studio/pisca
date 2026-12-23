package tech.foyang.pisca.core.domain.farm

/**
 * Le nom de la ferme : facultatif (CA-01.1), lu par le splash (CA-00.1) et plus tard par le reçu
 * (CA-51.2). Le modèle de données ne fixe pas de longueur ; [MAX_NAME_LENGTH] est un choix de M1d,
 * consigné dans son journal : assez pour « Audrey Aqua Fish SARL de Bonabéri », et deux lignes au
 * plus sur le splash avant l'ellipse.
 */
public object FarmRules {
    public const val MAX_NAME_LENGTH: Int = 60

    /** Le nom tel qu'il sera enregistré : sans espaces autour ; `null` s'il est vide ou absent. */
    public fun name(raw: String?): String? = raw?.trim()?.takeIf { it.isNotEmpty() }

    /** Vrai si [raw], une fois nettoyé, tient dans [MAX_NAME_LENGTH] caractères. */
    public fun nameFits(raw: String?): Boolean = (name(raw)?.length ?: 0) <= MAX_NAME_LENGTH
}
