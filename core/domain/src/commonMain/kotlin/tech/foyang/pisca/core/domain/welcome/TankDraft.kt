package tech.foyang.pisca.core.domain.welcome

import tech.foyang.pisca.core.model.TankKind
import tech.foyang.pisca.core.model.TankShape

/** Un bac décrit à l'accueil, pas encore enregistré. */
public data class TankDraft(
    val name: String,
    val kind: TankKind,
    val shape: TankShape,
)
