package tech.foyang.pisca.feature.settings.welcome

import tech.foyang.pisca.core.domain.welcome.WelcomeProgress

/** Ce qu'il faut garder pour reprendre l'accueil ici, à la même question. */
internal fun WelcomeUiState.progress(): WelcomeProgress =
    WelcomeProgress(
        farmName = farmName,
        countryCode = countryCode,
        speciesId = speciesId,
        cycleStarted = cycleStarted,
        measuringBoxGrams = measuringBoxGrams,
        tanks = tanks,
        step = step.name,
        tankIndex = tankIndex,
        revisitingTank = revisitingTank,
    )

/**
 * L'accueil repris où il avait été laissé. Une question qui n'existe plus, ou un bac qui n'est plus là, ramène au début :
 * les réponses, elles, restent.
 */
internal fun WelcomeUiState.resuming(left: WelcomeProgress): WelcomeUiState {
    // Déjà des réponses à l'écran : elles sont plus récentes que celles du fichier.
    if (progress() != WelcomeUiState().progress()) return this
    val asked = WelcomeStep.entries.firstOrNull { it.name == left.step } ?: WelcomeStep.Farm
    val step = if (asked >= WelcomeStep.Tank && left.tankIndex !in left.tanks.indices) WelcomeStep.Farm else asked
    return copy(
        farmName = left.farmName,
        countryCode = left.countryCode,
        speciesId = left.speciesId,
        cycleStarted = left.cycleStarted,
        measuringBoxGrams = left.measuringBoxGrams,
        tanks = left.tanks,
        step = step,
        tankIndex = if (step == WelcomeStep.Farm) 0 else left.tankIndex,
        revisitingTank = left.revisitingTank && step == WelcomeStep.Tank,
    )
}
