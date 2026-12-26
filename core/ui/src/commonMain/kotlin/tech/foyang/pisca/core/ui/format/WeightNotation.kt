package tech.foyang.pisca.core.ui.format

/**
 * Comment un poids s'écrit et se dit : les symboles (« g », « kg »), les noms lus par TalkBack, au singulier et
 * au pluriel, et le mot qui dit un écart négatif (« moins »). Les textes viennent des ressources de core:ui
 * (rememberWeightNotation).
 */
public class WeightNotation(
    public val gramSymbol: String,
    public val kilogramSymbol: String,
    public val gram: SpokenUnit,
    public val kilogram: SpokenUnit,
    public val minusWord: String,
)
