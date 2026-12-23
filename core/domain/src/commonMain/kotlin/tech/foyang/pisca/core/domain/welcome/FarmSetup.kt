package tech.foyang.pisca.core.domain.welcome

import tech.foyang.pisca.core.model.Farm

/**
 * L'enregistrement de l'accueil : la ferme et ses bacs, en une seule transaction. Une coupure au
 * milieu ne laisse jamais une ferme sans bac (CA-01.5).
 */
public fun interface FarmSetup {
    public suspend fun complete(draft: FarmDraft): Farm
}
