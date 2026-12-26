package tech.foyang.pisca.core.domain.welcome

/**
 * Un pays proposé à l'accueil, lu dans son pack (CA-01.2) : le choisir règle la devise, la langue et
 * le fuseau sans autre saisie.
 *
 * @property taxRegime le régime fiscal du pack (« IGS »), que montre un changement de pays.
 */
public data class CountryChoice(
    val code: String,
    val currencyCode: String,
    val defaultLanguage: String,
    val timeZone: String,
    val taxRegime: String,
)
