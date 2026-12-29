package tech.foyang.pisca.core.domain.welcome

import tech.foyang.pisca.core.model.FarmId

/** Où l'app s'ouvre (CA-01.5) : Aujourd'hui seulement avec une ferme active et au moins un bac. */
public sealed interface StartDestination {
    public data object Loading : StartDestination

    public data object Welcome : StartDestination

    /** La base vient d'une version plus récente de l'app : elle reste fermée. */
    public data object NewerData : StartDestination

    public data class Today(
        val farmId: FarmId,
    ) : StartDestination
}
