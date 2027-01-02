package tech.foyang.pisca.core.domain.stocking

import tech.foyang.pisca.core.domain.engine.stock.StockReading
import tech.foyang.pisca.core.domain.engine.stock.TakeoverRefusal
import tech.foyang.pisca.core.domain.engine.twin.WeightEstimate
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.model.Money

/**
 * Ce que l'app comprend de la saisie, avant tout enregistrement (CA-10.2, CA-11.3). Une valeur `null` ne peut pas encore
 * se dire : il manque une réponse, ou l'espèce n'a pas de modèle.
 *
 * @property day le jour du cycle.
 * @property stock l'effectif d'aujourd'hui, avec sa fourchette, ou « inconnu ».
 * @property weight le poids moyen d'un lot déjà en cours : celui de l'éleveur, sinon la courbe du modèle (CA-10.3).
 * @property biomassG le poids total dans le bac.
 * @property spent la somme de ce qui est écrit ; `null` si aucune dépense ne l'est.
 * @property load la charge prévue à la récolte d'un lot neuf.
 * @property impossible le calcul qui ne tombe pas juste, quand la reprise est refusée.
 */
public data class StockingPreview(
    val day: Int? = null,
    val stock: StockReading? = null,
    val weight: WeightEstimate? = null,
    val biomassG: Estimate? = null,
    val spent: Money? = null,
    val load: HarvestLoad? = null,
    val impossible: TakeoverRefusal? = null,
)
