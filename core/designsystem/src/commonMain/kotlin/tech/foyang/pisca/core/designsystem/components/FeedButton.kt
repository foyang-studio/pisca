package tech.foyang.pisca.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.motion.PiscaMotion
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaShapeToken
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * Le bouton « Nourri » (composants.md §3), le geste le plus fréquent de l'app. Un appui enregistre tout de
 * suite, sans dialogue ([onFeed], retour haptique CONFIRM) ; l'appelant affiche ensuite le message éphémère
 * avec Annuler. Un appui long ouvre « Nourri autrement » ([onFeedOtherwise]).
 *
 * Au repos, une pilule ; pressé, un carré arrondi ; fait, une carte : la forme suit un ressort `fastSpatial`.
 *
 * @param label le verbe (« Nourri ») ; une fois fait, « Nourri ✓ ».
 * @param quantity la quantité portée par le bouton (« 2,1 kg », ou « 11,5 boîtes · 2,1 kg » à satiété).
 * @param lateText en retard : « en retard de 40 min ».
 * @param spokenText « Nourri, bac A, 2,1 kilos, repas de 7 heures » ; TalkBack ajoute « bouton ».
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
public fun FeedButton(
    state: FeedState,
    label: String,
    spokenText: String,
    onFeed: () -> Unit,
    modifier: Modifier = Modifier,
    quantity: String? = null,
    lateText: String? = null,
    onFeedOtherwise: (() -> Unit)? = null,
) {
    val motion = PiscaTheme.motion
    val haptics = LocalHapticFeedback.current
    if (state == FeedState.Upcoming) {
        UpcomingFeedButton(spokenText, onFeed, modifier, motion, haptics)
        return
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val enabled = state != FeedState.Disabled && state != FeedState.Done
    val corner by animateDpAsState(
        targetValue =
            when {
                state == FeedState.Done -> PiscaComponentTokens.FeedButton.doneShape.cornerOr(PiscaComponentTokens.FeedButton.height)
                pressed -> PiscaComponentTokens.FeedButton.shapePressed.cornerOr(PiscaComponentTokens.FeedButton.height)
                else -> PiscaComponentTokens.FeedButton.shape.cornerOr(PiscaComponentTokens.FeedButton.height)
            },
        animationSpec = motion.fastSpatial(),
    )
    val colors = state.colors()
    val container by animateColorAsState(colors.container, motion.defaultEffects())
    val content by animateColorAsState(colors.content, motion.defaultEffects())
    val feed = {
        haptics.performHapticFeedback(motion.hapticConfirm)
        onFeed()
    }
    val feedOtherwise =
        onFeedOtherwise?.let { action ->
            {
                haptics.performHapticFeedback(motion.hapticLongPress)
                action()
            }
        }
    val lateBorder = BorderStroke(PiscaComponentTokens.CostGauge.marker, PiscaTheme.domain.attention.color)
    Surface(
        color = container,
        contentColor = content,
        shape = RoundedCornerShape(corner),
        border = lateBorder.takeIf { state == FeedState.Late },
        modifier =
            modifier
                .defaultMinSize(minWidth = PiscaComponentTokens.FeedButton.minWidth, minHeight = PiscaComponentTokens.FeedButton.height)
                .feedInteraction(spokenText, enabled, interaction, feed, feedOtherwise),
    ) {
        FeedButtonContent(state, label, quantity, lateText)
    }
}

/** Le verbe et son icône, la quantité, le retard écrit. */
@Composable
private fun FeedButtonContent(
    state: FeedState,
    label: String,
    quantity: String?,
    lateText: String?,
) {
    Column(
        modifier = Modifier.padding(horizontal = PiscaSpacing.space5, vertical = PiscaSpacing.space2),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
            Icon(if (state == FeedState.Done) PiscaIcons.Check else PiscaIcons.Feed, contentDescription = null)
            Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
        quantity?.takeIf { state != FeedState.Done }?.let {
            Text(it, style = PiscaTheme.numeric.moneySmall, textAlign = TextAlign.Center)
        }
        lateText?.takeIf { state == FeedState.Late }?.let {
            Text(it, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
        }
    }
}

/** Un appui nourrit, un appui long ouvre « Nourri autrement » ; TalkBack lit [spokenText] et offre les deux actions. */
private fun Modifier.feedInteraction(
    spokenText: String,
    enabled: Boolean,
    interaction: MutableInteractionSource,
    feed: () -> Unit,
    feedOtherwise: (() -> Unit)?,
): Modifier =
    clearAndSetSemantics {
        contentDescription = spokenText
        role = Role.Button
        if (enabled) {
            onClick {
                feed()
                true
            }
            feedOtherwise?.let { action ->
                onLongClick {
                    action()
                    true
                }
            }
        } else {
            disabled()
        }
    }.combinedClickable(
        interactionSource = interaction,
        indication = null,
        enabled = enabled,
        onClick = feed,
        onLongClick = feedOtherwise,
    )

/** Plus tard : un bouton icône tonal de 56 dp, sans texte ; l'heure est dans la colonne de gauche. */
@Composable
private fun UpcomingFeedButton(
    spokenText: String,
    onFeed: () -> Unit,
    modifier: Modifier,
    motion: PiscaMotion,
    haptics: HapticFeedback,
) {
    FilledTonalIconButton(
        onClick = {
            haptics.performHapticFeedback(motion.hapticConfirm)
            onFeed()
        },
        modifier = modifier.size(PiscaLayout.touchTargetCritical).clearAndSetSemantics { contentDescription = spokenText },
        colors =
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
    ) {
        Icon(PiscaIcons.Feed, contentDescription = null)
    }
}

/**
 * Le mode « À satiété » (US-20b) : le bouton porte la quantité proposée, un tap la valide. Deux boutons
 * tonals de 48 dp, « − ½ » et « + ½ », l'ajustent avant, sans rien valider, avec un retour haptique `tick`.
 * La ration calculée reste lisible dessous (« référence : 2,1 kg »).
 *
 * @param lessSpoken « une demi-boîte de moins » ; [moreSpoken] « une demi-boîte de plus ».
 */
@Composable
public fun SatietyFeedControl(
    feedButton: @Composable () -> Unit,
    referenceText: String,
    lessSpoken: String,
    moreSpoken: String,
    onLess: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
    lessEnabled: Boolean = true,
) {
    val motion = PiscaTheme.motion
    val haptics = LocalHapticFeedback.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
            AdjustButton(PiscaIcons.Remove, lessSpoken, lessEnabled) {
                haptics.performHapticFeedback(motion.hapticTick)
                onLess()
            }
            feedButton()
            AdjustButton(PiscaIcons.Add, moreSpoken, enabled = true) {
                haptics.performHapticFeedback(motion.hapticTick)
                onMore()
            }
        }
        Text(referenceText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AdjustButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    spoken: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(PiscaLayout.touchTargetMin).clearAndSetSemantics { contentDescription = spoken },
    ) {
        Icon(icon, contentDescription = null)
    }
}

private class FeedColors(
    val container: Color,
    val content: Color,
)

@Composable
private fun FeedState.colors(): FeedColors =
    when (this) {
        FeedState.Due, FeedState.Late, FeedState.Upcoming -> {
            FeedColors(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
        }

        FeedState.Done -> {
            FeedColors(PiscaTheme.domain.success.container, PiscaTheme.domain.success.onContainer)
        }

        FeedState.Disabled -> {
            FeedColors(
                MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_CONTAINER_ALPHA),
                MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_CONTENT_ALPHA),
            )
        }
    }

/** Le rayon d'un token de forme ; la pilule prend la moitié de la hauteur. */
internal fun PiscaShapeToken.cornerOr(height: Dp): Dp = radius ?: (height / 2)

/** Opacités Material des éléments désactivés. */
private const val DISABLED_CONTAINER_ALPHA = 0.12f
private const val DISABLED_CONTENT_ALPHA = 0.38f
