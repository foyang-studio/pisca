package tech.foyang.pisca.core.domain.husbandry

import tech.foyang.pisca.core.domain.engine.meal.FedMeal
import tech.foyang.pisca.core.model.Money
import tech.foyang.pisca.core.model.PiscaId
import tech.foyang.pisca.core.domain.engine.meal.Appetite as MealAppetite

/** Ce qui arrive à un lot, en ajout seul (ADR-006 §1). Une erreur se corrige par un événement inverse. */
public sealed interface HusbandryEntry {
    public val kind: EntryKind

    /**
     * Un repas donné. L'appétit se note après, par [Appetite] : [meal] n'en porte pas. [reference] est la ration de
     * référence de ce repas, si elle était connue.
     */
    public data class Meal(
        val meal: FedMeal,
        val feedId: String? = null,
        val reference: MealReference? = null,
    ) : HusbandryEntry {
        init {
            require(meal.appetite == null) { "l'appétit est un événement à part" }
        }

        override val kind: EntryKind get() = EntryKind.Meal
    }

    /** L'appétit noté après le repas [mealId] (CA-22.1) ; le dernier noté l'emporte. */
    public data class Appetite(
        val mealId: PiscaId,
        val appetite: MealAppetite,
    ) : HusbandryEntry {
        override val kind: EntryKind get() = EntryKind.Appetite
    }

    /** [causeId] est la cause choisie dans la liste du pack, facultative (CA-30.1). */
    public data class Deaths(
        val count: Long,
        val causeId: String? = null,
    ) : HusbandryEntry {
        init {
            require(count > 0) { "nombre de morts positif attendu : $count" }
        }

        override val kind: EntryKind get() = EntryKind.Deaths
    }

    /**
     * Des poissons vendus. [count] peut manquer pour des ventes d'avant la reprise, connues en kg seulement (CA-10.1) :
     * l'effectif devient alors inconnu. Une vente du jour au kilo a toujours un nombre : celui de l'éleveur, ou celui
     * que [RecordSale] déduit du poids moyen, et [countEstimated] le dit.
     * [total] n'existe qu'à la reprise ; l'argent des ventes arrive en M3.
     */
    public data class Sale(
        val count: Long?,
        val weightG: Long? = null,
        val total: Money? = null,
        val countEstimated: Boolean = false,
    ) : HusbandryEntry {
        init {
            require(count != null || weightG != null) { "une vente a un nombre ou un poids" }
            require(!countEstimated || (count != null && weightG != null)) { "un nombre estimé vient d'un poids" }
            require(count == null || count > 0) { "nombre vendu positif attendu : $count" }
            require(weightG == null || weightG > 0) { "poids vendu positif attendu : $weightG" }
            require(total == null || !total.isNegative) { "total négatif" }
        }

        override val kind: EntryKind get() = EntryKind.Sale
    }

    public data class Weighing(
        val sample: WeighingSample,
    ) : HusbandryEntry {
        override val kind: EntryKind get() = EntryKind.Weighing
    }

    /** Un comptage total, ou partiel : « au moins [count] ». */
    public data class Count(
        val count: Long,
        val partial: Boolean = false,
    ) : HusbandryEntry {
        init {
            require(count >= 0) { "comptage négatif : $count" }
        }

        override val kind: EntryKind get() = EntryKind.Count
    }

    /** « Entre [range] », ou « je ne sais pas » quand elle est `null` (CA-10.6). */
    public data class StockDeclared(
        val range: LongRange?,
    ) : HusbandryEntry {
        init {
            require(range == null || (range.first >= 0 && !range.isEmpty())) { "fourchette déclarée incohérente : $range" }
        }

        override val kind: EntryKind get() = EntryKind.StockDeclaration
    }

    /** Ce qui était déjà dépensé à la reprise (CA-10.1) : [feedBags] sacs à [bagPrice], et [otherSpending] en un total. */
    public data class OpeningCosts(
        val feedBags: Long,
        val bagPrice: Money,
        val otherSpending: Money,
    ) : HusbandryEntry {
        init {
            require(feedBags >= 0 && !bagPrice.isNegative && !otherSpending.isNegative) { "dépenses négatives" }
            require(bagPrice.currency == otherSpending.currency) { "une seule devise par ferme attendue" }
        }

        override val kind: EntryKind get() = EntryKind.OpeningCosts
    }

    /**
     * Le lot est clôturé (US-13) ; [remainder] est `null` si l'éleveur ne dit pas ce qui reste. L'effectif n'est pas
     * remis à zéro. S'écrit par [BatchRepository.close] ; la réouverture est son événement inverse.
     */
    public data class Closure(
        val remainder: BatchRemainder? = null,
    ) : HusbandryEntry {
        override val kind: EntryKind get() = EntryKind.Closure
    }
}
