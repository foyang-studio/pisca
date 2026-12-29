package tech.foyang.pisca.core.domain.welcome

import tech.foyang.pisca.core.domain.tank.TankDraft

/**
 * Où en est l'accueil : les réponses telles qu'écrites, même incomplètes, et la question ouverte. Rien n'est jugé ici ;
 * les règles attendent la fin (FarmDraftRules).
 *
 * @property step le nom de la question ouverte, choisi par l'écran.
 * @property revisitingTank le bac ouvert l'a été depuis la fin : le retour y ramène.
 */
public data class WelcomeProgress(
    val farmName: String = "",
    val countryCode: String? = null,
    val speciesId: String? = null,
    val cycleStarted: Boolean = false,
    val measuringBoxGrams: Int? = null,
    val tanks: List<TankDraft> = emptyList(),
    val step: String? = null,
    val tankIndex: Int = 0,
    val revisitingTank: Boolean = false,
)
