package tech.foyang.pisca.core.domain.welcome

/**
 * Une espèce proposée à l'accueil, lue dans son pack. [names] est indexé par code de langue (`fr`,
 * `en`, `latin`) ; [provisional] marque des données encore à confirmer (CA-01.4).
 */
public data class SpeciesChoice(
    val id: String,
    val names: Map<String, String>,
    val provisional: Boolean,
)
