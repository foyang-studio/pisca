package tech.foyang.pisca.core.ui.weight

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.ui.format.CycleDayFormatter
import tech.foyang.pisca.core.ui.format.SpokenUnit
import tech.foyang.pisca.core.ui.format.WeightFormatter
import tech.foyang.pisca.core.ui.format.WeightNotation
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.cycle_day_spoken
import tech.foyang.pisca.core.ui.resources.cycle_day_symbol
import tech.foyang.pisca.core.ui.resources.weight_gram_many
import tech.foyang.pisca.core.ui.resources.weight_gram_one
import tech.foyang.pisca.core.ui.resources.weight_gram_symbol
import tech.foyang.pisca.core.ui.resources.weight_kilogram_many
import tech.foyang.pisca.core.ui.resources.weight_kilogram_one
import tech.foyang.pisca.core.ui.resources.weight_kilogram_symbol
import tech.foyang.pisca.core.ui.resources.weight_spoken_minus

/** L'écriture des poids, tirée des ressources : à passer aux formateurs hors composition (axes d'un graphique). */
@Composable
public fun rememberWeightNotation(): WeightNotation =
    WeightNotation(
        gramSymbol = stringResource(Res.string.weight_gram_symbol),
        kilogramSymbol = stringResource(Res.string.weight_kilogram_symbol),
        gram = SpokenUnit(stringResource(Res.string.weight_gram_one), stringResource(Res.string.weight_gram_many)),
        kilogram = SpokenUnit(stringResource(Res.string.weight_kilogram_one), stringResource(Res.string.weight_kilogram_many)),
        minusWord = stringResource(Res.string.weight_spoken_minus),
    )

/** Un poids écrit : « 235 g », « 1,24 kg ». */
@Composable
public fun formattedWeight(grams: Long): String = WeightFormatter.format(grams, rememberWeightNotation())

/** Un poids lu par TalkBack : « 235 grammes », « 1,24 kilogramme ». */
@Composable
public fun spokenWeight(grams: Long): String = WeightFormatter.spoken(grams, rememberWeightNotation())

/** Le symbole du jour de cycle (« J »), pour un formateur d'axe. */
@Composable
public fun cycleDaySymbol(): String = stringResource(Res.string.cycle_day_symbol)

/** Un jour du cycle écrit : « J12 ». */
@Composable
public fun formattedCycleDay(day: Int): String = CycleDayFormatter.short(day, cycleDaySymbol())

/** Un jour du cycle lu : « jour 12 ». */
@Composable
public fun spokenCycleDay(day: Int): String = stringResource(Res.string.cycle_day_spoken, CycleDayFormatter.spokenNumber(day))
