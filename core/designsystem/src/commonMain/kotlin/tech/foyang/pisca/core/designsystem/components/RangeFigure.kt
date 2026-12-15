package tech.foyang.pisca.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * Un chiffre avec sa fourchette (composants.md §2) : « entre 230 et 241 ». La valeur centrale en grand ;
 * dessous, une règle où la bande `water.band` couvre la fourchette et un trait `water.deep` marque
 * l'estimation ; les bornes ; la base de l'estimation. Quand la fourchette se resserre (après une pesée),
 * la bande glisse vers ses nouvelles bornes.
 *
 * Les textes arrivent formatés par `core:ui`. [low], [estimate] et [high] ne servent qu'à placer la bande.
 * Une fourchette de largeur nulle s'affiche comme un chiffre simple, sans règle.
 *
 * @param refineLabel en fourchette large : la puce d'action « Pèse pour préciser ».
 * @param spokenText la lecture TalkBack : « Environ 235 poissons, entre 230 et 241, d'après la pesée du 2 décembre ».
 */
@Composable
public fun RangeFigure(
    valueText: String,
    lowText: String,
    highText: String,
    basisText: String,
    spokenText: String,
    low: Long,
    estimate: Long,
    high: Long,
    modifier: Modifier = Modifier,
    confidence: RangeConfidence = RangeConfidence.Tight,
    refineLabel: String? = null,
    onRefine: () -> Unit = {},
) {
    require(low <= estimate && estimate <= high) { "fourchette incohérente" }
    val exact = low == high
    Column(modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
        Column(Modifier.clearAndSetSemantics { contentDescription = spokenText }) {
            Text(valueText, style = PiscaTheme.numeric.moneyLarge, color = MaterialTheme.colorScheme.onSurface)
            if (!exact) {
                RangeRuler(low = low, estimate = estimate, high = high, wide = confidence == RangeConfidence.Wide)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(lowText, style = PiscaTheme.numeric.figureRange, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        highText,
                        style = PiscaTheme.numeric.figureRange,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                    )
                }
            }
            Text(basisText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (!exact && confidence == RangeConfidence.Wide && refineLabel != null) {
            AssistChip(
                onClick = onRefine,
                label = { Text(refineLabel) },
                colors =
                    AssistChipDefaults.assistChipColors(
                        containerColor = PiscaTheme.domain.attention.container,
                        labelColor = PiscaTheme.domain.attention.onContainer,
                    ),
                border = null,
            )
        }
    }
}

/**
 * La règle : la bande de la fourchette, centrée, occupe une part fixe de la largeur (étroite ou large),
 * et le trait de l'estimation y prend sa place réelle entre les bornes.
 */
@Composable
private fun RangeRuler(
    low: Long,
    estimate: Long,
    high: Long,
    wide: Boolean,
) {
    val motion = PiscaTheme.motion
    val share by animateFloatAsState(if (wide) WIDE_SHARE else TIGHT_SHARE, motion.slowSpatial())
    val position = (estimate - low).toFloat() / (high - low).toFloat()
    val mark by animateFloatAsState(position, motion.slowSpatial())
    val band = PiscaTheme.domain.water.band
    val deep = PiscaTheme.domain.water.deep
    val track = MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.fillMaxWidth().height(PiscaSpacing.space4)) {
        val stroke = PiscaComponentTokens.CostGauge.marker.toPx()
        val mid = size.height / 2
        drawLine(track, Offset(0f, mid), Offset(size.width, mid), strokeWidth = stroke / 2, cap = StrokeCap.Round)
        val bandWidth = size.width * share
        val start = (size.width - bandWidth) / 2
        drawRoundRect(
            color = band,
            alpha = PiscaComponentTokens.FigureRange.BAND_OPACITY,
            topLeft = Offset(start, 0f),
            size = Size(bandWidth, size.height),
            cornerRadius = CornerRadius(size.height / 2),
        )
        val x = start + bandWidth * mark
        drawLine(deep, Offset(x, 0f), Offset(x, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

/** Part de la règle couverte par la bande : la largeur dit la précision, pas l'échelle. */
private const val TIGHT_SHARE = 0.4f
private const val WIDE_SHARE = 0.85f
