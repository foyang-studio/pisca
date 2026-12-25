package tech.foyang.pisca.core.ui.format

/**
 * Comment un poids s'écrit et se dit : les symboles (« g », « kg ») et les noms lus par TalkBack, au
 * singulier et au pluriel. Les textes viennent des ressources de core:ui (rememberWeightNotation).
 */
public class WeightNotation(
    public val gramSymbol: String,
    public val kilogramSymbol: String,
    public val gramOne: String,
    public val gramMany: String,
    public val kilogramOne: String,
    public val kilogramMany: String,
)
