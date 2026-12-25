package tech.foyang.pisca.core.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.shape.toShape
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.tokens.PiscaStroke
import kotlin.math.log10
import kotlin.math.pow

/** Un poste du coût de revient (aliment, alevins, autres), montré quand la jauge se déplie. */
@Immutable
public data class CostPart(
    val label: String,
    val amountText: String,
    val amount: Long,
)

/**
 * La jauge de coût (composants.md §6) : le coût de revient du kg face au prix de vente, sans graphique à lire.
 *
 * Une barre de 0 au plafond (le plus grand du prix et du coût, arrondi à 1, 2 ou 5 × 10ⁿ : une base tronquée
 * exagère) ; le segment rempli est le coût, un repère vertical marque le prix. Le remplissage est `primary`
 * sous 85 % du prix, latérite de 85 à 100 %, `error` au-delà, avec une icône et [lossText]. Un appui déplie
 * la barre en postes ([parts]) : une seule forme arrondie, remplie de segments à angles droits. La zone
 * d'attention et la perte se disent aussi par une icône et un mot ([attentionText], [lossText]), pas par
 * la seule couleur (ENF-5.6).
 *
 * Sans prix de vente (prix du marché non renseigné, nul), la jauge montre le coût seul, sans repère ni
 * zone, et [marginText] dit pourquoi ; jamais d'exception à l'écran.
 *
 * @param cost et [price] en unités mineures du même kg : ils ne servent qu'à la géométrie et au seuil.
 * @param costText « 1 080 F/kg » ; [marginText] « marge 920 F/kg », ou « prix de vente non renseigné ».
 * @param expandedLabel et [collapsedLabel] : l'action d'un appui (« masquer les postes », « voir les postes »).
 * @param spokenText « Coût de revient 1 080 francs le kilo, prix de vente 2 000, marge 920 francs le kilo, 54 % du prix ».
 */
@Composable
public fun CostGauge(
    cost: Long,
    price: Long?,
    costText: String,
    marginText: String,
    lossText: String,
    spokenText: String,
    modifier: Modifier = Modifier,
    attentionText: String? = null,
    parts: List<CostPart> = emptyList(),
    expandedLabel: String? = null,
    collapsedLabel: String? = null,
    initiallyExpanded: Boolean = false,
) {
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded && parts.isNotEmpty()) }
    val motion = PiscaTheme.motion
    val shownCost = cost.coerceAtLeast(0)
    val shownPrice = price?.takeIf { it > 0 }
    val zone = shownPrice?.let { CostZone.of(shownCost, it) } ?: CostZone.Margin
    val fill = zone.color()
    val ceiling = niceCeiling(maxOf(shownCost, shownPrice ?: 0))
    val costShare by animateFloatAsState(shownCost.toFloat() / ceiling, motion.defaultSpatial())
    val priceShare = shownPrice?.let { it.toFloat() / ceiling }
    val partColors = partColors()
    val expandable = parts.isNotEmpty()
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    if (expandable) {
                        // Le bouton dit son action (« voir les postes ») et son état, déplié ou replié, par les
                        // actions d'accessibilité Expand / Collapse ; les postes dépliés sont lus avec lui.
                        Modifier
                            .clickable(onClickLabel = if (expanded) expandedLabel else collapsedLabel, role = Role.Button) {
                                expanded = !expanded
                            }.semantics {
                                if (expanded) {
                                    collapse(expandedLabel) {
                                        expanded = false
                                        true
                                    }
                                } else {
                                    expand(collapsedLabel) {
                                        expanded = true
                                        true
                                    }
                                }
                            }
                    } else {
                        Modifier
                    },
                ),
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1),
    ) {
        Column(
            Modifier.clearAndSetSemantics { contentDescription = spokenText },
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1),
        ) {
            Text(costText, style = PiscaTheme.numeric.moneyMedium, color = MaterialTheme.colorScheme.onSurface)
            GaugeBar(costShare, priceShare, fill, parts.takeIf { expanded && expandable }.orEmpty(), partColors)
            MarginLine(zone, fill, if (zone == CostZone.Loss) lossText else attentionText, marginText)
        }
        AnimatedVisibility(
            visible = expanded && expandable,
            enter = expandVertically(motion.defaultSpatial()) + fadeIn(motion.defaultEffects()),
            exit = shrinkVertically(motion.defaultSpatial()) + fadeOut(motion.fastEffects()),
        ) {
            PartsLegend(parts, partColors)
        }
    }
}

/** La barre : [fillShare] (le coût) rempli (ou découpé en postes, [parts] non vide), le trait du prix à [markerShare], s'il est connu. */
@Composable
private fun GaugeBar(
    fillShare: Float,
    markerShare: Float?,
    fill: Color,
    parts: List<CostPart>,
    partColors: List<Color>,
) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val outline = MaterialTheme.colorScheme.outline
    val marker = MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.fillMaxWidth().height(PiscaComponentTokens.CostGauge.height)) {
        val corner = CornerRadius(size.height / 2)
        drawRoundRect(track, cornerRadius = corner)
        drawRoundRect(outline, cornerRadius = corner, style = Stroke(width = Stroke.HairlineWidth))
        val filled = size.width * fillShare.coerceIn(0f, 1f)
        if (parts.isNotEmpty()) {
            val total = parts.sumOf { it.amount }.coerceAtLeast(1)
            val outlinePath = Path().apply { addRoundRect(RoundRect(0f, 0f, filled, size.height, corner)) }
            clipPath(outlinePath) {
                var x = 0f
                parts.forEachIndexed { i, part ->
                    val w = filled * part.amount / total
                    drawRect(partColors[i % partColors.size], topLeft = Offset(x, 0f), size = Size(w, size.height))
                    x += w
                }
            }
        } else {
            drawRoundRect(fill, size = Size(filled, size.height), cornerRadius = corner)
        }
        if (markerShare != null) {
            val px = size.width * markerShare
            val m = PiscaStroke.emphasis.toPx()
            drawRect(marker, topLeft = Offset(px - m / 2, -m), size = Size(m, size.height + 2 * m))
        }
    }
}

/**
 * La marge au kg. En zone d'attention ou en perte, une icône et un mot ([word]) la précèdent, dans la couleur
 * de la zone : la couleur n'est jamais seule à porter le sens (ENF-5.6).
 */
@Composable
private fun MarginLine(
    zone: CostZone,
    fill: Color,
    word: String?,
    marginText: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
        if (zone != CostZone.Margin) {
            Icon(zone.icon(), contentDescription = null, tint = fill, modifier = Modifier.size(PiscaSpacing.space5))
            word?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = fill) }
            Text(marginText, style = MaterialTheme.typography.bodyMedium, color = fill)
        } else {
            Text(marginText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun CostZone.icon() = if (this == CostZone.Loss) PiscaIcons.Warning else PiscaIcons.Clock

/** La légende des postes, dépliée sous la barre. */
@Composable
private fun PartsLegend(
    parts: List<CostPart>,
    partColors: List<Color>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
        parts.forEachIndexed { i, part ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
                Box(
                    Modifier
                        .size(PiscaSpacing.space3)
                        .clip(PiscaComponentTokens.CostGauge.shape.toShape())
                        .background(partColors[i % partColors.size]),
                )
                Text(part.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(part.amountText, style = PiscaTheme.numeric.moneySmall)
            }
        }
    }
}

/** La zone du coût par rapport au prix : marge, attention (85 à 100 %), perte. */
internal enum class CostZone {
    Margin,
    Attention,
    Loss,
    ;

    companion object {
        fun of(
            cost: Long,
            price: Long,
        ): CostZone =
            when {
                cost > price -> Loss
                cost * RATIO_SCALE >= price * (PiscaComponentTokens.CostGauge.ATTENTION_RATIO * RATIO_SCALE).toLong() -> Attention
                else -> Margin
            }

        /** Le seuil se compare en entiers, sans virgule flottante sur les montants (R1). */
        private const val RATIO_SCALE = 100L
    }
}

/** Le plafond de l'échelle : la première valeur 1, 2 ou 5 × 10ⁿ au moins égale à [value]. */
internal fun niceCeiling(value: Long): Float {
    if (value <= 0) return 1f
    val exponent = log10(value.toDouble()).toInt()
    val base = 10.0.pow(exponent)
    val step = NICE_STEPS.first { it * base >= value }
    return (step * base).toFloat()
}

private val NICE_STEPS = listOf(1.0, 2.0, 5.0, 10.0)

@Composable
private fun CostZone.color(): Color =
    when (this) {
        CostZone.Margin -> MaterialTheme.colorScheme.primary
        CostZone.Attention -> PiscaTheme.domain.attention.color
        CostZone.Loss -> MaterialTheme.colorScheme.error
    }

@Composable
private fun partColors(): List<Color> =
    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.secondary)
