package tech.foyang.pisca.core.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.color.resolveColorScheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * Le choix des couleurs (composants.md §8) : cinq pastilles en groupe de boutons radio. Chaque pastille est
 * peinte avec les tokens de la palette qu'elle montre, dans le mode en cours. La sélection se dit par la
 * forme (disque → carré arrondi, ressort `fastSpatial`), un anneau et une coche, pas par la couleur seule.
 *
 * Les flèches parcourent le groupe au clavier ; la pastille indisponible est sautée. Un appui sur elle
 * appelle [onUnavailable], qui montre le même message que [unavailableNote].
 *
 * @param label le nom de chaque palette (« Eau profonde »…), lu dans les ressources par l'appelant.
 * @param dynamicSeed la couleur source du fond d'écran ; nulle, la Dynamique est indisponible.
 * @param unavailableNote sous le groupe quand la Dynamique est indisponible (« … Pisca affiche Eau profonde »).
 * @param unavailableState l'état lu par TalkBack sur la pastille indisponible (« disponible sur Android 12 et plus »).
 * @param invariantsNote la phrase fixe sous le groupe (« L'argent, les alertes… gardent toujours leurs couleurs »).
 */
@Composable
public fun PaletteSwatchGroup(
    selected: PiscaPalette,
    onSelect: (PiscaPalette) -> Unit,
    label: (PiscaPalette) -> String,
    dynamicSeed: Color?,
    unavailableNote: String,
    unavailableState: String,
    invariantsNote: String,
    onUnavailable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = LocalFocusManager.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3)) {
        FlowRow(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .selectableGroup()
                    .onPreviewKeyEvent { event ->
                        val direction =
                            when (event.key) {
                                Key.DirectionRight -> FocusDirection.Next
                                Key.DirectionLeft -> FocusDirection.Previous
                                else -> null
                            }
                        if (direction != null && event.type == KeyEventType.KeyDown) focus.moveFocus(direction) else false
                    },
            horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
        ) {
            PiscaPalette.entries.forEach { palette ->
                val available = palette != PiscaPalette.Dynamic || dynamicSeed != null
                PaletteSwatch(
                    palette = palette,
                    label = label(palette),
                    selected = palette == selected,
                    available = available,
                    unavailableState = unavailableState,
                    dynamicSeed = dynamicSeed,
                    onClick = { if (available) onSelect(palette) else onUnavailable() },
                )
            }
        }
        if (dynamicSeed == null) {
            Text(unavailableNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(invariantsNote, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PaletteSwatch(
    palette: PiscaPalette,
    label: String,
    selected: Boolean,
    available: Boolean,
    unavailableState: String,
    dynamicSeed: Color?,
    onClick: () -> Unit,
) {
    val motion = PiscaTheme.motion
    val dark = MaterialTheme.colorScheme.background.luminance() < HALF
    val scheme = remember(palette, dark, dynamicSeed) { resolveColorScheme(palette, dark, dynamicSeed) }
    val tokens = PiscaComponentTokens.PaletteSwatch
    val corner by animateDpAsState(
        if (selected) tokens.selectedShape.cornerOr(tokens.size) else tokens.shape.cornerOr(tokens.size),
        motion.fastSpatial(),
    )
    val shape = RoundedCornerShape(corner)
    val interaction =
        if (available) {
            Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
        } else {
            Modifier
                .focusProperties { canFocus = false }
                .clickable(onClick = onClick)
                .semantics {
                    disabled()
                    stateDescription = unavailableState
                }
        }
    Column(
        modifier =
            Modifier
                .widthIn(min = tokens.size)
                .heightIn(min = tokens.minHeight)
                .then(interaction)
                .semantics(mergeDescendants = true) { contentDescription = label }
                .alpha(if (available) 1f else tokens.DISABLED_OPACITY),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1),
    ) {
        SwatchTile(palette, scheme, selected, shape)
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else null,
            color = if (available) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

/** Le carré de la palette : primaire en haut, conteneur et secondaire en bas, l'anneau et la coche choisis. */
@Composable
private fun SwatchTile(
    palette: PiscaPalette,
    scheme: ColorScheme,
    selected: Boolean,
    shape: Shape,
) {
    val motion = PiscaTheme.motion
    val tokens = PiscaComponentTokens.PaletteSwatch
    val ring = MaterialTheme.colorScheme.primary
    val wallpaper = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier =
            Modifier
                .size(tokens.size)
                .then(if (selected) Modifier.border(tokens.ring, ring, shape) else Modifier)
                .clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(tokens.size)) {
            val half = size.width / 2
            drawRect(scheme.primary, size = Size(size.width, half))
            drawRect(scheme.primaryContainer, topLeft = Offset(0f, half), size = Size(half, half))
            drawRect(scheme.secondary, topLeft = Offset(half, half), size = Size(half, half))
            if (palette == PiscaPalette.Dynamic) {
                val side = size.width * WALLPAPER_SHARE
                drawRect(wallpaper, topLeft = Offset(size.width - side - side / 2, side / 2), size = Size(side, side))
            }
        }
        androidx.compose.animation.AnimatedVisibility(
            selected,
            enter = fadeIn(motion.fastEffects()),
            exit = fadeOut(motion.fastEffects()),
        ) {
            Icon(PiscaIcons.Check, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(tokens.check))
        }
    }
}

private const val HALF = 0.5f

/** Le petit carré « fond d'écran » de la pastille Dynamique, en part du diamètre. */
private const val WALLPAPER_SHARE = 0.28f
