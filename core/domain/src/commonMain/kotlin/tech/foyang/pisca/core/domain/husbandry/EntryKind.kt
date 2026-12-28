package tech.foyang.pisca.core.domain.husbandry

/** La nature d'un événement d'élevage. Le code est sa table, et le type de son opération d'outbox. */
public enum class EntryKind(
    public val code: String,
) {
    Meal("meal_event"),
    Appetite("appetite_event"),
    Deaths("death_event"),
    Sale("sale_event"),
    Weighing("weighing_event"),
    Count("count_event"),
    StockDeclaration("stock_declaration_event"),
    OpeningCosts("opening_cost_event"),
    Closure("closure_event"),
    ;

    public companion object {
        /** Ce que lit l'effectif (ADR-006 §5). */
        public val STOCK: Set<EntryKind> = setOf(Deaths, Sale, Count, StockDeclaration)
    }
}
