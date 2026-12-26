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
}
