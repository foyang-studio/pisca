package tech.foyang.pisca.core.domain.tank

import tech.foyang.pisca.core.model.TankShape
import tech.foyang.pisca.core.model.TankType
import tech.foyang.pisca.core.model.species.FeedingMode

/**
 * Un bac décrit, pas encore enregistré : à l'accueil (US-02) ou ajouté ensuite. [feedingMode] vaut
 * par défaut « À satiété », le `meals.defaultMode` du pack Clarias (CA-20b.1).
 */
public data class TankDraft(
    val name: String,
    val type: TankType,
    val shape: TankShape,
    val feedingMode: FeedingMode = FeedingMode.Satiety,
)
