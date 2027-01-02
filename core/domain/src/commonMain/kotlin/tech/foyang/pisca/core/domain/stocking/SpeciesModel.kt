package tech.foyang.pisca.core.domain.stocking

import tech.foyang.pisca.core.model.pack.PackValue
import tech.foyang.pisca.core.model.species.SpeciesParameters

/**
 * Ce que le pack d'une espèce propose à l'écran d'un lot : un modèle, jamais une valeur enregistrée à la place de l'éleveur.
 *
 * @property names le nom de l'espèce par code de langue (`fr`, `en`, `latin`).
 * @property stockingWeightG le poids habituel d'un jeune à l'achat (`stocking.defaultWeightG`).
 */
public data class SpeciesModel(
    val names: Map<String, String>,
    val parameters: SpeciesParameters,
    val stockingWeightG: PackValue<Double>,
)
