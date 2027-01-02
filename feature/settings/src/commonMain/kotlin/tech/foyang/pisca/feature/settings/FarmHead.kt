package tech.foyang.pisca.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.water.WaterClock
import tech.foyang.pisca.core.domain.tank.TankOverview
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.ui.format.PiscaNumbers
import tech.foyang.pisca.core.ui.tank.TankPicture
import tech.foyang.pisca.feature.settings.resources.Res
import tech.foyang.pisca.feature.settings.resources.settings_batches
import tech.foyang.pisca.feature.settings.resources.settings_tank_day
import tech.foyang.pisca.feature.settings.resources.settings_tank_empty
import tech.foyang.pisca.feature.settings.resources.settings_tanks
import tech.foyang.pisca.feature.settings.resources.settings_water
import tech.foyang.pisca.feature.settings.resources.settings_water_label

/**
 * La ferme, dans l'eau de l'en-tête : son nom, ses trois chiffres, et ses bacs dessinés, chacun avec ses silures s'il a un lot.
 * Toucher un bac ouvre sa fiche. Un texte très grossi prend la place des dessins.
 *
 * @param wrapped la ferme a tout un côté de la pliure : ses bacs passent à la ligne au lieu de défiler.
 */
@Composable
internal fun FarmHead(
    farm: FarmGlance,
    clock: WaterClock,
    onOpenTank: (TankId) -> Unit,
    wrapped: Boolean = false,
) {
    val inset = Modifier.padding(horizontal = PiscaLayout.marginCompact)
    farm.name?.let { Text(it, inset, style = MaterialTheme.typography.titleMedium) }
    if (farm.tanks.isEmpty()) return
    FlowRow(
        inset.padding(vertical = PiscaSpacing.space3),
        horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space6),
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
    ) {
        Figure(PiscaNumbers.group(farm.tanks.size.toLong()), pluralStringResource(Res.plurals.settings_tanks, farm.tanks.size))
        val tenths = (farm.liters + LITERS_PER_TENTH / 2) / LITERS_PER_TENTH
        Figure(stringResource(Res.string.settings_water, PiscaNumbers.decimal(tenths, 1)), stringResource(Res.string.settings_water_label))
        Figure(PiscaNumbers.group(farm.batches.toLong()), pluralStringResource(Res.plurals.settings_batches, farm.batches))
    }
    if (!PiscaTheme.enlarged) DrawnTanks(farm.tanks, clock, onOpenTank, wrapped)
}

@Composable
private fun DrawnTanks(
    tanks: List<TankOverview>,
    clock: WaterClock,
    onOpenTank: (TankId) -> Unit,
    wrapped: Boolean,
) {
    // Un bac seul, ou tout un côté de la pliure, se dessine en grand ; plusieurs défilent, et le dernier visible, coupé, dit qu'il y en a d'autres.
    val width = if (wrapped || tanks.size == 1) ALONE else AMONG
    val drawn = @Composable { one: TankOverview -> DrawnTank(one, clock, Modifier.width(width)) { onOpenTank(one.tank.id) } }
    if (wrapped) {
        FlowRow(Modifier.padding(horizontal = PiscaLayout.marginCompact - TILE)) { for (tank in tanks) drawn(tank) }
    } else {
        LazyRow(
            Modifier.fillMaxWidth().padding(bottom = PiscaSpacing.space4),
            // Chaque bac a sa marge, pour que rien ne soit rogné dans ses coins : son nom reste aligné sur le titre.
            contentPadding = PaddingValues(horizontal = PiscaLayout.marginCompact - TILE),
            horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space1),
        ) {
            items(tanks, key = { it.tank.id.value }) { drawn(it) }
        }
    }
}

@Composable
private fun Figure(
    value: String,
    label: String,
) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun DrawnTank(
    overview: TankOverview,
    clock: WaterClock,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
) {
    val tank = overview.tank
    Surface(
        onClick = onOpen,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = Color.Transparent,
        contentColor = LocalContentColor.current,
    ) {
        Column(Modifier.padding(TILE), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
            TankPicture(tank.shape, tank.type, overview.current != null, Modifier.fillMaxWidth(), onWater = true, clock = clock)
            Text(tank.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val batch = overview.current
            val stage = batch?.let { stringResource(Res.string.settings_tank_day, it.day.toString()) }
            Text(stage ?: stringResource(Res.string.settings_tank_empty), style = MaterialTheme.typography.bodySmall)
        }
    }
}

private const val LITERS_PER_TENTH = 100L

private val TILE = PiscaSpacing.space2

private val AMONG = PiscaSpacing.space16 * 2

private val ALONE = PiscaSpacing.space16 * 3
