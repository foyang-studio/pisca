package tech.foyang.pisca.core.model.species

import tech.foyang.pisca.core.model.pack.PackValue

/**
 * Ce que le moteur de ration lit dans le SpeciesPack : la table FAO, le raccord, la table de terrain (ration
 * et granulé), les bornes de température, le plafond de poids, les coefficients d'appétit et les repas.
 */
public data class RationParameters(
    val faoTable: FaoRationTable,
    val blend: RationBlend,
    val fieldTable: List<FeedingRow>,
    val temperature: RationTemperature,
    val weightCeilingG: PackValue<Double>,
    val appetiteDefault: PackValue<Double>,
    val appetiteEconomy: PackValue<Double>,
    val meals: List<MealRule>,
) {
    init {
        require(fieldTable.isNotEmpty()) { "table de terrain vide" }
        require(fieldTable.all { it.toG > it.fromG } && fieldTable.zipWithNext().all { (a, b) -> b.fromG >= a.toG }) {
            "table de terrain : classes croissantes et disjointes attendues (fromG < toG, puis la suivante)"
        }
        require(meals.mapNotNull { it.belowG }.isStrictlyIncreasing()) { "repas : bornes strictement croissantes attendues" }
        require(temperature.veryReducedAtOrBelowC <= temperature.maxTableC) {
            "ration.temperature : seuil très réduit au-dessus de la table"
        }
        require(meals.isNotEmpty() && meals.last().belowG == null) { "repas : la dernière marche n'a pas de borne" }
    }
}
