package tech.foyang.pisca.core.domain.welcome

import tech.foyang.pisca.core.model.Farm

/**
 * L'enregistrement de l'accueil : la ferme, ses bacs et la ferme active, en une seule transaction.
 * Une coupure au milieu ne laisse ni ferme sans bac (CA-01.5), ni ferme créée mais pas active : au
 * redémarrage, l'accueil ne recrée pas une seconde ferme.
 */
public fun interface FarmSetup {
    public suspend fun complete(draft: FarmDraft): Farm
}
