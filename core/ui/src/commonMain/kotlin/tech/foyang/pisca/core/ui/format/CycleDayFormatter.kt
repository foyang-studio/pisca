package tech.foyang.pisca.core.ui.format

/**
 * Le jour du cycle d'un lot, compté depuis la mise en charge : « J12 » sur un axe ou dans un tableau,
 * « jour 12 » pour TalkBack. Le symbole et le modèle lu viennent des ressources de core:ui.
 */
public object CycleDayFormatter {
    /** 12 → « J12 » ; 120 → « J120 » (pas de séparateur : un jour de cycle n'atteint pas le millier). */
    public fun short(
        day: Int,
        symbol: String,
    ): String = symbol + spokenNumber(day)

    /** Le nombre seul, que le modèle lu (« jour %1$s ») entoure. Un jour de cycle n'est jamais négatif. */
    public fun spokenNumber(day: Int): String {
        require(day >= 0) { "jour de cycle négatif : $day" }
        return day.toString()
    }
}
