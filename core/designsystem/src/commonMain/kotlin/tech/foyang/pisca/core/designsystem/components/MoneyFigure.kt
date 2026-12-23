package tech.foyang.pisca.core.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import kotlinx.coroutines.delay
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.motion.PiscaMotion
import tech.foyang.pisca.core.designsystem.shape.toShape
import tech.foyang.pisca.core.designsystem.tokens.PiscaShapeToken
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * Un montant déjà formaté (composants.md §1). Le formateur de `core:ui` pose les espaces fines, le signe et
 * le symbole du pack pays ; ce composant n'arrondit et ne calcule rien.
 *
 * Le montant ne rapetisse jamais. Trop large (texte à 200 %, écran étroit), il passe à la ligne au seul
 * endroit que le formateur laisse sécable, entre le nombre et la devise ; si le nombre seul ne tient pas à
 * côté de la flèche, la flèche passe au-dessus et le nombre prend toute la largeur. En dernier recours, si le
 * nombre seul dépasse encore la largeur, il passe à la ligne entre deux groupes de chiffres, jamais dans un
 * groupe ; le signe reste collé au premier groupe. La lecture TalkBack ne change pas.
 *
 * Quand [text] change, l'ancienne valeur glisse vers le haut et s'efface, la nouvelle monte. [change], s'il
 * est donné, s'affiche dessous dans une puce éphémère (« −1 450 F »), qui s'efface d'elle-même ; TalkBack
 * l'annonce par [changeSpokenText].
 *
 * @param spokenText la lecture TalkBack du montant.
 */
@Composable
public fun MoneyFigure(
    text: String,
    spokenText: String,
    modifier: Modifier = Modifier,
    style: MoneyStyle = MoneyStyle.Medium,
    tone: MoneyTone = MoneyTone.Neutral,
    change: String? = null,
    changeSpokenText: String? = change,
) {
    val motion = PiscaTheme.motion
    val textStyle = style.textStyle()
    // `moneyHero` reste toujours en onSurface (≥ 13:1) : la flèche dit le sens.
    val color = if (style == MoneyStyle.Hero) MaterialTheme.colorScheme.onSurface else tone.color()
    val arrow = tone.arrow()
    val measurer = rememberTextMeasurer()
    // La plus longue partie insécable : le nombre, que rien ne doit couper.
    val widest =
        remember(text, textStyle, measurer) {
            text.split(' ').maxOf { measurer.measure(it, textStyle, softWrap = false, maxLines = 1).size.width }
        }
    val gap = with(LocalDensity.current) { PiscaSpacing.space1.roundToPx() }
    Column(modifier, horizontalAlignment = Alignment.Start) {
        Layout(
            content = {
                arrow?.let { ToneArrow(it, tone) }
                Figure(text, textStyle.copy(color = color), motion)
                Figure(remember(text) { groupBreakable(text) }, textStyle.copy(color = color), motion)
            },
            modifier = Modifier.clearAndSetSemantics { contentDescription = spokenText },
            measurePolicy = figurePolicy(widest, gap, hasArrow = arrow != null),
        )
        ChangeChip(text, change, changeSpokenText, motion)
    }
}

/**
 * Le même montant, avec une coupure possible après chaque espace qui sépare deux groupes de chiffres (une
 * espace sans chasse, U+200B). Le signe et la devise ne changent pas : « −12 345 » ne se coupe jamais avant
 * le premier groupe.
 */
internal fun groupBreakable(text: String): String = text.replace(GROUP_SEPARATOR) { it.value + ZERO_WIDTH_BREAK }

private val GROUP_SEPARATOR = Regex("""(?<=\d)[\u202F\u00A0](?=\d)""")
private const val ZERO_WIDTH_BREAK = '\u200B'

/**
 * La flèche à côté du montant ; au-dessus si le nombre seul ([widest], en pixels) ne tient pas à côté d'elle.
 * Le montant prend alors toute la largeur et ne passe à la ligne qu'à l'espace sécable du formateur ; si le
 * nombre dépasse encore, la variante coupable entre groupes (le dernier enfant) le remplace.
 */
private fun figurePolicy(
    widest: Int,
    gap: Int,
    hasArrow: Boolean,
) = MeasurePolicy { measurables, constraints ->
    val arrowPlaceable = if (!hasArrow) null else measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
    val arrowRoom = arrowPlaceable?.let { it.width + gap } ?: 0
    val stacked = arrowPlaceable != null && constraints.hasBoundedWidth && widest > constraints.maxWidth - arrowRoom
    val figureMax = figureMaxWidth(constraints, stacked, arrowRoom)
    val tooWide = constraints.hasBoundedWidth && widest > figureMax
    val figures = measurables.takeLast(2)
    val figure = figures[if (tooWide) 1 else 0].measure(Constraints(maxWidth = figureMax, maxHeight = constraints.maxHeight))
    val arrowW = arrowPlaceable?.width ?: 0
    val arrowH = arrowPlaceable?.height ?: 0
    val width = if (stacked) maxOf(arrowW, figure.width) else arrowRoom + figure.width
    val height = if (stacked) arrowH + figure.height else maxOf(arrowH, figure.height)
    layout(
        width.coerceIn(constraints.minWidth, constraints.maxWidth),
        height.coerceIn(constraints.minHeight, constraints.maxHeight),
    ) {
        if (stacked) {
            arrowPlaceable.place(0, 0)
            figure.place(0, arrowH)
        } else {
            arrowPlaceable?.place(0, (height - arrowH) / 2)
            figure.place(arrowRoom, (height - figure.height) / 2)
        }
    }
}

/** La largeur laissée au nombre : toute la ligne s'il est seul ou empilé, sinon ce qu'il reste à côté de la flèche. */
private fun figureMaxWidth(
    constraints: Constraints,
    stacked: Boolean,
    arrowRoom: Int,
): Int = if (stacked || !constraints.hasBoundedWidth) constraints.maxWidth else (constraints.maxWidth - arrowRoom).coerceAtLeast(0)

@Composable
private fun ToneArrow(
    arrow: ImageVector,
    tone: MoneyTone,
) {
    Icon(arrow, contentDescription = null, tint = tone.color(), modifier = Modifier.size(PiscaSpacing.space6))
}

/** Le montant, qui ne passe à la ligne qu'aux espaces sécables du formateur. */
@Composable
private fun Figure(
    text: String,
    style: TextStyle,
    motion: PiscaMotion,
) {
    AnimatedContent(targetState = text, transitionSpec = { valueChange(motion) }) { value ->
        BasicText(value, style = style)
    }
}

/**
 * La puce de variation. Elle revient à chaque nouvelle valeur, même si la variation est la même, et elle
 * vit hors du nœud du montant pour que TalkBack l'annonce.
 */
@Composable
private fun ChangeChip(
    value: String,
    change: String?,
    spoken: String?,
    motion: PiscaMotion,
) {
    var visible by remember(value, change) { mutableStateOf(change != null) }
    LaunchedEffect(value, change) {
        if (change != null) {
            delay(motion.changeChipHoldMillis.toLong())
            visible = false
        }
    }
    AnimatedVisibility(
        visible = visible && change != null,
        enter = fadeIn(motion.fastEffects()),
        exit = fadeOut(motion.defaultEffects()),
        modifier =
            Modifier.clearAndSetSemantics {
                liveRegion = LiveRegionMode.Polite
                spoken?.let { contentDescription = it }
            },
    ) {
        Text(
            text = change.orEmpty(),
            style = PiscaTheme.numeric.moneySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier =
                Modifier
                    .padding(top = PiscaSpacing.space1)
                    .background(MaterialTheme.colorScheme.secondaryContainer, PiscaShapeToken.Full.toShape())
                    .padding(horizontal = PiscaSpacing.space2, vertical = PiscaSpacing.space0),
        )
    }
}

/** La nouvelle valeur monte, l'ancienne glisse vers le haut et s'efface ; en place en mouvement réduit. */
private fun valueChange(motion: PiscaMotion): ContentTransform =
    if (motion.reduced) {
        fadeIn(motion.defaultEffects()) togetherWith fadeOut(motion.defaultEffects())
    } else {
        (slideInVertically(motion.defaultSpatial()) { it / 2 } + fadeIn(motion.defaultEffects())) togetherWith
            (slideOutVertically(motion.defaultSpatial()) { -it / 2 } + fadeOut(motion.fastEffects()))
    }

@Composable
private fun MoneyStyle.textStyle(): TextStyle =
    when (this) {
        MoneyStyle.Hero -> PiscaTheme.numeric.moneyHero
        MoneyStyle.Large -> PiscaTheme.numeric.moneyLarge
        MoneyStyle.Medium -> PiscaTheme.numeric.moneyMedium
        MoneyStyle.Small -> PiscaTheme.numeric.moneySmall
    }

@Composable
private fun MoneyTone.color(): Color =
    when (this) {
        MoneyTone.Neutral -> MaterialTheme.colorScheme.onSurface
        MoneyTone.Gain -> PiscaTheme.domain.success.color
        MoneyTone.Loss -> MaterialTheme.colorScheme.error
    }

private fun MoneyTone.arrow() =
    when (this) {
        MoneyTone.Neutral -> null
        MoneyTone.Gain -> PiscaIcons.ArrowUp
        MoneyTone.Loss -> PiscaIcons.ArrowDown
    }
