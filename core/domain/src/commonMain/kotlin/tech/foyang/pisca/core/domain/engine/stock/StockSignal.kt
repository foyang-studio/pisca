package tech.foyang.pisca.core.domain.engine.stock

/** Ce que l'estimation de l'effectif signale à l'interface, sans texte : l'écran choisit sa carte. */
public enum class StockSignal {
    /**
     * Plus de poissons sont sortis (ventes, morts déclarés) que l'estimation n'en comptait : l'estimation
     * était trop basse. La carte « compte ton bac » s'en sert (PRD §4).
     */
    CountAdvised,

    /** La fourchette déclarée n'a aucune valeur commune avec l'estimation d'avant : signalé, jamais refusé. */
    DeclarationContradicts,

    /**
     * Une vente au kilo depuis la base n'a qu'un nombre estimé : l'effectif s'affiche comme estimé, même quand sa
     * fourchette est réduite à un nombre. Un comptage total ou une déclaration l'efface.
     */
    EstimatedSale,
}
