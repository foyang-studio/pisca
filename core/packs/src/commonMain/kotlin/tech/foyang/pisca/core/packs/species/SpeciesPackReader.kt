package tech.foyang.pisca.core.packs.species

import kotlinx.serialization.json.JsonArray
import tech.foyang.pisca.core.model.pack.PackValue
import tech.foyang.pisca.core.model.species.CurvePoint
import tech.foyang.pisca.core.model.species.DensityParameters
import tech.foyang.pisca.core.model.species.FaoRationTable
import tech.foyang.pisca.core.model.species.FcrThresholds
import tech.foyang.pisca.core.model.species.FeedingRow
import tech.foyang.pisca.core.model.species.GrowthCurve
import tech.foyang.pisca.core.model.species.GrowthParameters
import tech.foyang.pisca.core.model.species.MealRule
import tech.foyang.pisca.core.model.species.MortalityParameters
import tech.foyang.pisca.core.model.species.RationBlend
import tech.foyang.pisca.core.model.species.RationParameters
import tech.foyang.pisca.core.model.species.RationTemperature
import tech.foyang.pisca.core.model.species.SpeciesParameters
import tech.foyang.pisca.core.model.species.TwinParameters
import tech.foyang.pisca.core.packs.InvalidPackException
import tech.foyang.pisca.core.packs.Pack
import tech.foyang.pisca.core.packs.PackType

/**
 * Lit, dans un SpeciesPack validé, les parties qu'utilisent les moteurs d'élevage (ADR-007 §1, porte de M2).
 * Un champ absent, mal nommé ou d'un autre type lève [InvalidPackException] au chargement, avec tous les
 * chemins fautifs : jamais au moment du calcul, et jamais avec une valeur par défaut inventée. Ce que les moteurs
 * supposent est vérifié aussi, par les constructeurs du modèle : axes et classes croissants, `blend.toG > fromG`,
 * taux dans [0, 1], seuils ordonnés. Les nombres qui servent à un arrondi ou à un seuil sont lus exacts.
 */
public object SpeciesPackReader {
    public fun read(pack: Pack): SpeciesParameters {
        require(pack.type == PackType.Species) { "${pack.id} n'est pas un SpeciesPack" }
        val fields = PackFields(pack.content)
        val parameters =
            runCatching {
                SpeciesParameters(
                    packId = pack.id,
                    packVersion = pack.version,
                    ration = ration(fields),
                    growth = growth(fields),
                    fcr = FcrThresholds(fields.decimalValue("fcr.good"), fields.decimalValue("fcr.bad"), fields.decimalValue("fcr.target")),
                    density =
                        DensityParameters(
                            maxKgPerM3Static = fields.doubleValue("density.maxKgPerM3Static"),
                            maxKgPerM3DailyRenewal = fields.doubleValue("density.maxKgPerM3DailyRenewal"),
                            expectedSurvival = fields.doubleValue("stocking.expectedSurvival"),
                        ),
                    mortality =
                        MortalityParameters(
                            defaultDailyRate = fields.doubleValue("mortality.defaultDailyRate"),
                            undeclaredDailyRate = fields.decimalValue("mortality.undeclaredDailyRate"),
                        ),
                    twin = twin(fields),
                    meals = MealParametersReader.meals(fields),
                    appetite = MealParametersReader.appetite(fields),
                    harvestFast = MealParametersReader.harvestFast(fields),
                )
            }
        // Une erreur de champ prime : la règle d'un constructeur qui échoue en est souvent la conséquence.
        if (fields.errors.isNotEmpty()) throw InvalidPackException(pack.id, fields.errors.toList())
        return parameters.getOrElse { throw InvalidPackException(pack.id, listOf(it.message ?: "incohérent")) }
    }

    /** Le poids habituel d'un jeune à l'achat (`stocking.defaultWeightG`) : l'écran le propose, aucun moteur ne le lit. */
    public fun stockingWeightG(pack: Pack): PackValue<Double> {
        val fields = PackFields(pack.content)
        val weight = fields.doubleValue("stocking.defaultWeightG")
        if (fields.errors.isNotEmpty()) throw InvalidPackException(pack.id, fields.errors.toList())
        return weight
    }

    private fun ration(fields: PackFields): RationParameters =
        RationParameters(
            faoTable =
                FaoRationTable(
                    weightAnchorsG = fields.doubles("ration.faoTable.weightAnchorsG"),
                    temperaturesC = fields.doubles("ration.faoTable.temperaturesC"),
                    pct =
                        fields.array("ration.faoTable.pct").orEmpty().mapIndexed { r, row ->
                            (row as? JsonArray).orEmpty().mapIndexed { c, cell -> fields.number(cell, "ration.faoTable.pct[$r][$c]") }
                        },
                    lowestWeightG =
                        fields.number(
                            (fields.array("ration.faoTable.weightClassesG")?.firstOrNull() as? JsonArray)?.firstOrNull(),
                            "ration.faoTable.weightClassesG[0][0]",
                        ),
                ),
            blend =
                RationBlend(
                    fromG = fields.doubleValue("ration.blend.fromG"),
                    toG = fields.doubleValue("ration.blend.toG"),
                    fieldReferenceC = fields.doubleValue("ration.blend.fieldReferenceC"),
                ),
            fieldTable =
                fields.objects("feedingTable.rows").mapIndexed { index, row ->
                    FeedingRow(row.double("fromG"), row.double("toG"), row.double("pctMin"), row.double("pctMax"), row.string("pelletMm"))
                        .also { fields.adopt("feedingTable.rows[$index]", row) }
                },
            temperature =
                RationTemperature(
                    maxTableC = fields.double("ration.temperature.maxTableC"),
                    alertAboveC = fields.double("ration.temperature.alertAboveC"),
                    veryReducedAtOrBelowC = fields.double("ration.temperature.veryReducedAtOrBelowC"),
                ),
            weightCeilingG = fields.doubleValue("ration.above800g.clampAboveG"),
            appetiteDefault = fields.doubleValue("ration.appetite.kDefault"),
            appetiteEconomy = fields.doubleValue("ration.appetite.kEconomy"),
            meals =
                fields.objects("meals.rule").mapIndexed { index, rule ->
                    val below = rule.element("belowG")?.takeUnless { it.isNullLiteral() }?.let { rule.double("belowG") }
                    MealRule(below, rule.int("meals")).also { fields.adopt("meals.rule[$index]", rule) }
                },
        )

    private fun twin(fields: PackFields): TwinParameters =
        TwinParameters(
            defaultSpreadPct = fields.doubleValue("weighing.defaultSpreadPct"),
            sampleConfidenceZ = fields.doubleValue("weighing.sampleConfidenceZ"),
            driftPctPerDay = fields.doubleValue("growth.driftPctPerDay"),
            curveOnlySpreadPct = fields.doubleValue("growth.curveOnlySpreadPct"),
            implausibleGrowthFactor = fields.doubleValue("weighing.implausibleGrowthFactor"),
            implausibleWithinDays = fields.doubleValue("weighing.implausibleWithinDays"),
            weighingReminderDays = fields.doubleValue("sampling.reminderDays"),
            targetWeightG = fields.doubleValue("harvest.defaultTargetWeightG"),
        )

    private fun growth(fields: PackFields): GrowthParameters {
        val curves =
            fields
                .obj("growth.curves")
                .orEmpty()
                .keys
                .map { id -> curve(fields, id) }
        return GrowthParameters(curves, fields.string("growth.defaultCurve"))
    }

    private fun curve(
        fields: PackFields,
        id: String,
    ): GrowthCurve =
        GrowthCurve(
            id = id,
            points =
                fields.array("growth.curves.$id.points").orEmpty().mapIndexed { index, point ->
                    val pair = (point as? JsonArray).orEmpty()
                    val at = "growth.curves.$id.points[$index]"
                    CurvePoint(day = fields.number(pair.getOrNull(0), "$at[0]").toInt(), grams = fields.number(pair.getOrNull(1), "$at[1]"))
                },
        )
}
