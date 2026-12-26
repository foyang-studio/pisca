package tech.foyang.pisca.core.designsystem.type

import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens
import kotlin.math.roundToInt

/** Les crans du réglage « Taille du texte » (identite.md §6.2), lus dans les tokens générés. */
public object PiscaTextSizes {
    /** Les six crans, en pour cent : 85 à 130. */
    public val stepsPercent: List<Int> = TextScaleTokens.steps.map { (it * PERCENT).roundToInt() }

    /** Le plafond de la taille cumulée (application × téléphone), en pour cent : 200. */
    public val maxCombinedPercent: Int = (TextScaleTokens.MAX_COMBINED * PERCENT).roundToInt()

    /** La taille cumulée, en pour cent, à partir de laquelle les cartes passent à une par ligne : 150. */
    public val singleColumnPercent: Int = (TextScaleTokens.SINGLE_COLUMN * PERCENT).roundToInt()

    private const val PERCENT = 100f
}
