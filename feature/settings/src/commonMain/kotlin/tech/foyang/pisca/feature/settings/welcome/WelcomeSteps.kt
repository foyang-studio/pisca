package tech.foyang.pisca.feature.settings.welcome

import tech.foyang.pisca.core.domain.welcome.WelcomeProblem

/**
 * Le chemin de l'accueil. Une question qui n'a qu'une réponse possible n'a pas d'écran : elle se lit sur le premier, déjà
 * réglée. Un second pays ou une seconde espèce dans les packs lui en donne un.
 */
internal val WelcomeUiState.steps: List<WelcomeStep>
    get() =
        WelcomeStep.entries.filter {
            when (it) {
                WelcomeStep.Country -> countries.size > 1
                WelcomeStep.Species -> species.size > 1
                else -> true
            }
        }

/** Parmi [all], ce qui se corrige sur l'écran ouvert. */
internal fun WelcomeUiState.problemsHere(all: List<WelcomeProblem> = problems): List<WelcomeProblem> =
    when (step) {
        WelcomeStep.Farm -> all.filter { it == WelcomeProblem.FarmNameTooLong }
        WelcomeStep.Tank -> all.filter { it is WelcomeProblem.Tank && it.index == tankIndex }
        WelcomeStep.Ready -> all
        WelcomeStep.Country, WelcomeStep.Species, WelcomeStep.Cycle -> emptyList()
    }

/** La question suivante, ou ce qu'il faut corriger avant. Le premier bac s'appelle [tankName] tant qu'on ne le renomme pas. */
internal fun WelcomeUiState.forward(
    all: List<WelcomeProblem>,
    tankName: String,
): WelcomeUiState {
    if (problemsHere(all).isNotEmpty()) return copy(attempted = true, problems = all)
    val next = steps[(steps.indexOf(step) + 1).coerceAtMost(steps.lastIndex)]
    return copy(
        step = next,
        tanks = if (next == WelcomeStep.Tank && tanks.isEmpty()) listOf(newTank(tankName)) else tanks,
        attempted = false,
        problems = emptyList(),
        revisitingTank = false,
    )
}

/** L'écran d'avant. Rien de saisi ne se perd, même incomplet. */
internal fun WelcomeUiState.backward(): WelcomeUiState =
    if (step == WelcomeStep.Tank && revisitingTank) {
        copy(step = WelcomeStep.Ready, revisitingTank = false)
    } else {
        copy(step = steps[(steps.indexOf(step) - 1).coerceAtLeast(0)])
    }

/** Depuis la fin, un bac se rouvre pour être complété ou corrigé. */
internal fun WelcomeUiState.opened(index: Int): WelcomeUiState = copy(step = WelcomeStep.Tank, tankIndex = index, revisitingTank = true)

internal fun WelcomeUiState.withNewTank(name: String): WelcomeUiState = copy(tanks = tanks + newTank(name)).opened(tanks.size)

/** Le bac ouvert est retiré. Le dernier reste : une ferme en a au moins un (CA-01.5). */
internal fun WelcomeUiState.withoutOpenTank(): WelcomeUiState =
    if (tanks.size < 2) this else copy(tanks = tanks.without(tankIndex), step = WelcomeStep.Ready, tankIndex = 0, revisitingTank = false)
