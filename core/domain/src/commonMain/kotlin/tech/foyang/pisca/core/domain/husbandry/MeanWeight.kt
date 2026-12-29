package tech.foyang.pisca.core.domain.husbandry

import kotlin.math.roundToLong

/** Le poids moyen de cette pesée, au gramme le plus proche. */
public val WeighingSample.meanWeightG: Long
    get() =
        when (this) {
            is WeighingSample.Together -> (totalG.toDouble() / count).roundToLong()
            is WeighingSample.OneByOne -> gramsEach.average().roundToLong()
            is WeighingSample.Estimated -> meanG
        }
