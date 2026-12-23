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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.delay
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.motion.PiscaMotion
import tech.foyang.pisca.core.designsystem.shape.toShape
import tech.foyang.pisca.core.designsystem.tokens.PiscaShapeToken
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/** L'importance d'un montant : le style de chiffres qu'il prend (tokens.md, `sys.numeric`). */
public enum class MoneyStyle { Hero, Large, Medium, Small }

/** Le sens d'un montant. Le gain et la perte portent aussi une flèche : la couleur ne parle jamais seule. */
public enum class MoneyTone { Neutral, Gain, Loss }

/**
 * Un montant déjà formaté (composants.md §1). Le formateur de `core:ui` pose les espaces fines, le signe et
 * le symbole du pack pays ; ce composant n'arrondit et ne calcule rien.
 *
 * Quand [text] change, l'ancienne valeur glisse vers le haut et s'efface, la nouvelle monte. [change], s'il
 * est donné, s'affiche dessous dans une puce éphémère (« −1 450 F »), qui s'efface d'elle-même.
 *
 * @param spokenText la lecture TalkBack, en toutes lettres (« cent quatre-vingt-quatorze mille francs CFA »).
 */
@Composable
public fun MoneyFigure(
    text: String,
    spokenText: String,
    modifier: Modifier = Modifier,
    style: MoneyStyle = MoneyStyle.Medium,
    tone: MoneyTone = MoneyTone.Neutral,
    change: String? = null,
) {
    val motion = PiscaTheme.motion
    val textStyle = style.textStyle()
    // `moneyHero` reste toujours en onSurface (≥ 13:1) : la flèche dit le sens.
    val color = if (style == MoneyStyle.Hero) MaterialTheme.colorScheme.onSurface else tone.color()
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = spokenText },
        horizontalAlignment = Alignment.Start,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
            tone.arrow()?.let { arrow ->
                Icon(arrow, contentDescription = null, tint = tone.color(), modifier = Modifier.size(PiscaSpacing.space6))
            }
            AnimatedContent(
                targetState = text,
                transitionSpec = { valueChange(motion) },
                modifier = Modifier.weight(1f, fill = false),
            ) { value ->
                // Un montant ne se coupe jamais : trop large (texte à 200 %, écran étroit), il rapetisse.
                BasicText(
                    value,
                    style = textStyle.copy(color = color),
                    maxLines = 1,
                    softWrap = false,
                    autoSize =
                        TextAutoSize.StepBased(
                            minFontSize = textStyle.fontSize * SMALLEST_SCALE,
                            maxFontSize = textStyle.fontSize,
                        ),
                )
            }
        }
        ChangeChip(change, motion)
    }
}

@Composable
private fun ChangeChip(
    change: String?,
    motion: PiscaMotion,
) {
    var visible by remember(change) { mutableStateOf(change != null) }
    LaunchedEffect(change) {
        if (change != null) {
            delay(motion.changeChipHoldMillis.toLong())
            visible = false
        }
    }
    AnimatedVisibility(
        visible = visible && change != null,
        enter = fadeIn(motion.fastEffects()),
        exit = fadeOut(motion.defaultEffects()),
        modifier = Modifier.clearAndSetSemantics { liveRegion = LiveRegionMode.Polite },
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

/** Le plus petit qu'un montant puisse devenir pour tenir sur une ligne : la moitié de son corps. */
private const val SMALLEST_SCALE = 0.5f
