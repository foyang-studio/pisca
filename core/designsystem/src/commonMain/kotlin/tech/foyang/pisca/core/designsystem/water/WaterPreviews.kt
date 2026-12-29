package tech.foyang.pisca.core.designsystem.water

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import tech.foyang.pisca.core.designsystem.ConfiguredPiscaTheme
import tech.foyang.pisca.core.designsystem.components.TaskState
import tech.foyang.pisca.core.designsystem.components.previews.PreviewFrame
import tech.foyang.pisca.core.designsystem.components.previews.PreviewMode
import tech.foyang.pisca.core.designsystem.components.previews.PreviewModeProvider
import tech.foyang.pisca.core.designsystem.gallery.PaletteProvider
import tech.foyang.pisca.core.designsystem.tokens.DynamicColorTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens

/** Une eau arrêtée au tour [turn] : une preview ne dépend pas de l'instant où on la regarde. */
@Composable
internal fun rememberStillWater(turn: Float = 0f): WaterClock = remember(turn) { WaterClock(mutableFloatStateOf(turn)) }

private val farmTank = TankOutline.Rectangular(lengthCm = 150, widthCm = 70, waterDepthCm = 100)
private val farmHeader = listOf("Samedi 26 décembre", "Audrey Aqua Fish", "2 bacs, 1 503 L d'eau")
private val roundTank = TankOutline.Round(diameterCm = 80, waterDepthCm = 100)

/** Les deux bacs de la ferme, un bac connu par son volume, puis des proportions extrêmes : étroit et profond, long et plat. */
@Preview
@Composable
internal fun TankShapesPreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    val clock = rememberStillWater()
    PreviewFrame(mode) {
        TankPair("150 × 70 × 100", farmTank, "80 × 100", roundTank, TankMaterial.Tarp, clock)
        TankPair("Volume", TankOutline.Unknown, "0", TankOutline.Round(0, 0), TankMaterial.Tarp, clock)
        TankPair("50 × 40 × 140", TankOutline.Rectangular(50, 40, 140), "400 × 80", TankOutline.Round(400, 80), TankMaterial.Plastic, clock)
        TankPair(
            "2 000 × 500 × 100",
            TankOutline.Rectangular(2_000, 500, 100),
            "60 × 40",
            TankOutline.Round(60, 40),
            TankMaterial.Concrete,
            clock,
        )
    }
}

@Preview
@Composable
internal fun TankMaterialsPreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    val clock = rememberStillWater()
    PreviewFrame(mode) {
        for (material in TankMaterial.entries) TankPair(material.name, farmTank, material.name, roundTank, material, clock)
    }
}

@Composable
private fun TankPair(
    left: String,
    first: TankOutline,
    right: String,
    second: TankOutline,
    material: TankMaterial,
    clock: WaterClock,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space4)) {
        for ((label, outline) in listOf(left to first, right to second)) {
            Column(Modifier.weight(1f)) {
                DrawnTank(outline, material, Modifier.fillMaxWidth(), clock = clock)
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Preview
@Composable
internal fun WaterHeaderPreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    val clock = rememberStillWater()
    PreviewFrame(mode) {
        WaterHeader(clock = clock, leading = iconRow) { HeaderText() }
        WaterHeader(clock = clock) {
            for (material in listOf(TankMaterial.Tarp, TankMaterial.Pond)) {
                DrawnTank(farmTank, material, Modifier.padding(horizontal = PiscaSpacing.space16), onWater = true, clock = clock)
            }
        }
    }
}

/** La place des icônes d'un écran, où nage le plus grand silure. */
private val iconRow: @Composable () -> Unit = { Spacer(Modifier.height(PiscaLayout.touchTargetMin)) }

@Composable
private fun HeaderText() {
    Column(Modifier.padding(PiscaSpacing.space5), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
        Text(farmHeader[0], style = MaterialTheme.typography.bodyMedium)
        Text(farmHeader[1], style = MaterialTheme.typography.headlineMedium)
        Text(farmHeader[2], style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview
@Composable
internal fun DayDropsPreview(
    @PreviewParameter(PreviewModeProvider::class) mode: PreviewMode,
) {
    PreviewFrame(mode) {
        DayDrops(day(TaskState.PastDone, TaskState.Now, TaskState.Upcoming, TaskState.Upcoming))
        DayDrops(day(TaskState.PastDone, TaskState.Skipped, TaskState.Late, TaskState.Upcoming, TaskState.Upcoming, TaskState.Upcoming))
    }
}

private fun day(vararg states: TaskState): List<DayDrop> =
    states.mapIndexed { i, state -> DayDrop("${7 + 2 * i} h", state, "${7 + 2 * i} heures, ${state.name}") }

/** L'en-tête, un bac et la journée dans chaque palette : l'eau suit la palette, comme ce qui l'entoure. */
@Preview
@Composable
internal fun WaterLightPreview(
    @PreviewParameter(PaletteProvider::class) palette: PiscaPalette,
) {
    WaterIn(palette, dark = false)
}

@Preview
@Composable
internal fun WaterDarkPreview(
    @PreviewParameter(PaletteProvider::class) palette: PiscaPalette,
) {
    WaterIn(palette, dark = true)
}

@Composable
private fun WaterIn(
    palette: PiscaPalette,
    dark: Boolean,
) {
    val clock = rememberStillWater()
    ConfiguredPiscaTheme(
        palette = palette,
        typePairing = PiscaTypePairing.Default,
        darkTheme = dark,
        textScale = TextScaleTokens.DEFAULT,
        reducedMotion = false,
        dynamicSeed = DynamicColorTokens.previewSeed,
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space4)) {
                WaterHeader(clock = clock, leading = iconRow) { HeaderText() }
                Row(Modifier.padding(horizontal = PiscaSpacing.space4), horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space4)) {
                    DrawnTank(farmTank, TankMaterial.Tarp, Modifier.weight(1f), clock = clock)
                    DrawnTank(roundTank, TankMaterial.Concrete, Modifier.weight(1f), clock = clock)
                }
                DayDrops(day(TaskState.PastDone, TaskState.Now, TaskState.Upcoming, TaskState.Upcoming))
            }
        }
    }
}
