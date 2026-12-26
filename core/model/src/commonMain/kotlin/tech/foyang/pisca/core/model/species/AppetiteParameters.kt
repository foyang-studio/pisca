package tech.foyang.pisca.core.model.species

import tech.foyang.pisca.core.model.pack.PackValue

/** L'ajustement de `k_appétit` par l'appétit observé et ses bornes (`ration.appetite`, CA-22.2 et CA-22.3). */
public data class AppetiteParameters(
    /** `stepUpAfterTwoEmptyMeals` : après deux repas de suite « tout mangé vite ». */
    val stepUp: PackValue<Double>,
    /** `stepDownOnLeftover` : après un « reste d'aliment ». */
    val stepDown: PackValue<Double>,
    /** `refusalNextDayFactor` : la ration du lendemain d'un « n'a pas mangé ». */
    val refusalNextDay: PackValue<Double>,
    val kMin: PackValue<Double>,
    val kMax: PackValue<Double>,
) {
    init {
        require(stepUp.value >= 1 && stepDown.value in 0.0..1.0 && refusalNextDay.value in 0.0..1.0) {
            "ration.appetite : hausse d'au moins 1, baisses dans [0, 1] attendues"
        }
        require(kMin.value > 0 && kMin.value <= 1 && kMax.value >= 1) { "ration.appetite : 0 < kMin ≤ 1 ≤ kMax attendu" }
    }
}
