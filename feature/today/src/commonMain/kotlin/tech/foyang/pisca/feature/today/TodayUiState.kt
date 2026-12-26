package tech.foyang.pisca.feature.today

import tech.foyang.pisca.core.model.Tank

/**
 * Ce que montre Aujourd'hui en M1 : la ferme et les bacs enregistrés, rien d'autre (R8).
 *
 * @property loaded faux tant que la base n'est pas lue : l'écran ne dit alors rien des bacs.
 * @property farmName `null` si la ferme n'a pas de nom (CA-01.1).
 */
public data class TodayUiState(
    val loaded: Boolean = false,
    val farmName: String? = null,
    val tanks: List<Tank> = emptyList(),
)
