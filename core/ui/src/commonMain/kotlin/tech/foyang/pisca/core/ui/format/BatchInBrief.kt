package tech.foyang.pisca.core.ui.format

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.model.Estimate
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.batch_day
import tech.foyang.pisca.core.ui.resources.batch_status
import tech.foyang.pisca.core.ui.resources.batch_stock_about
import tech.foyang.pisca.core.ui.resources.batch_stock_at_least
import tech.foyang.pisca.core.ui.resources.batch_stock_exact
import tech.foyang.pisca.core.ui.resources.batch_stock_unknown

/** Un lot en une ligne : « Jour 12 · environ 235 dans le bac ». Sans [stock], faute de modèle de l'espèce, le jour seul. */
@Composable
public fun batchInBrief(
    day: Int,
    stock: String?,
): String {
    val written = stringResource(Res.string.batch_day, day.toString())
    return if (stock == null) written else stringResource(Res.string.batch_status, written, stock)
}

/** L'effectif en quelques mots : estimé, sinon le minimum prouvé [atLeast], sinon « nombre inconnu ». Jamais zéro à sa place. */
@Composable
public fun stockInBrief(
    fish: Estimate?,
    atLeast: Long? = null,
): String =
    when {
        fish != null && fish.isExact -> stringResource(Res.string.batch_stock_exact, PiscaNumbers.group(fish.value))
        fish != null -> stringResource(Res.string.batch_stock_about, PiscaNumbers.group(fish.value))
        atLeast != null -> stringResource(Res.string.batch_stock_at_least, PiscaNumbers.group(atLeast))
        else -> stringResource(Res.string.batch_stock_unknown)
    }
