package tech.foyang.pisca.core.designsystem.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.color.resolveScenery
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.water.stillWater

/**
 * Le choix des couleurs (composants.md §8) : cinq eaux en groupe de boutons radio. Chacune est peinte avec le décor de la palette
 * qu'elle montre, dans le mode en cours : on choisit ce qu'on verra en tête de chaque écran. La sélection se dit par la forme
 * (coins plus serrés, ressort `fastSpatial`), un anneau et une coche, pas par la couleur seule.
 *
 * Ces eaux sont immobiles : une seule eau vit à l'écran, celle de l'en-tête. Les flèches parcourent le groupe au clavier ; l'eau
 * indisponible est sautée. Un appui sur elle appelle [onUnavailable] : la raison est déjà écrite dans [unavailableNote].
 *
 * @param label le nom de chaque palette (« Eau profonde »…), lu dans les ressources par l'appelant.
 * @param dynamicSeed la couleur source du fond d'écran ; nulle, la Dynamique est indisponible.
 * @param unavailableNote sous le groupe quand la Dynamique est indisponible (« … Pisca affiche Eau profonde »).
 * @param unavailableState l'état lu par TalkBack sur l'eau indisponible (« disponible sur Android 12 et plus »).
 * @param invariantsNote la phrase fixe sous le groupe (« L'argent, la réussite et les alertes gardent… »).
 */
@Composable
public fun WaterChoiceGroup(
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
                                Key.DirectionRight, Key.DirectionDown -> FocusDirection.Next
                                Key.DirectionLeft, Key.DirectionUp -> FocusDirection.Previous
                                else -> null
                            }
                        if (direction != null && event.type == KeyEventType.KeyDown) focus.moveFocus(direction) else false
                    },
            horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
            // Un texte très grossi prend toute la largeur : aucun nom n'est coupé.
            maxItemsInEachRow = if (PiscaTheme.enlarged) 1 else PiscaComponentTokens.WaterChoice.COLUMNS,
        ) {
            PiscaPalette.entries.forEach { palette ->
                if (palette == PiscaPalette.Dynamic && dynamicSeed == null) {
                    UnavailableWater(label(palette), palette == selected, unavailableState, onUnavailable, Modifier.weight(1f))
                } else {
                    WaterChoice(palette, label(palette), palette == selected, dynamicSeed, { onSelect(palette) }, Modifier.weight(1f))
                }
            }
        }
        if (dynamicSeed == null) {
            Text(unavailableNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(invariantsNote, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WaterChoice(
    palette: PiscaPalette,
    label: String,
    selected: Boolean,
    dynamicSeed: Color?,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val dark = PiscaTheme.dark
    val scenery = remember(palette, dark, dynamicSeed) { resolveScenery(palette, dark, dynamicSeed) }
    ChoiceTile(
        selected = selected,
        modifier = modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        fill = Modifier.stillWater(scenery) { aboveName(size.width, this) },
    ) {
        ChoiceName(label, selected, scenery.header.content)
        if (selected) {
            Icon(
                PiscaIcons.Check,
                contentDescription = null,
                tint = scenery.header.content,
                modifier = Modifier.align(Alignment.TopEnd).size(PiscaComponentTokens.WaterChoice.check),
            )
        }
    }
}

/** L'eau au-dessus du nom, à gauche de la coche : cette place reste libre à toutes les tailles de texte. */
private fun aboveName(
    width: Float,
    density: Density,
): Rect =
    with(density) {
        val check = (PiscaComponentTokens.WaterChoice.check + PiscaSpacing.space3).toPx()
        Rect(PiscaSpacing.space3.toPx(), 0f, width - check, check)
    }

/** La Dynamique sans fond d'écran à lire : un bouton radio quand même, sans eau, désactivé, qui dit pourquoi. */
@Composable
private fun UnavailableWater(
    label: String,
    selected: Boolean,
    state: String,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    ChoiceTile(
        selected = selected,
        modifier =
            modifier
                .focusProperties { canFocus = false }
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .semantics {
                    disabled()
                    stateDescription = state
                },
        fill = Modifier.background(MaterialTheme.colorScheme.surfaceVariant),
    ) { ChoiceName(label, selected, MaterialTheme.colorScheme.onSurfaceVariant) }
}

/** La tuile : son anneau reste à distance de l'eau, pour se voir même quand il a presque sa couleur. */
@Composable
private fun ChoiceTile(
    selected: Boolean,
    modifier: Modifier,
    fill: Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = PiscaComponentTokens.WaterChoice
    val corner by animateDpAsState(
        if (selected) tokens.selectedShape.cornerOr(tokens.minHeight) else tokens.shape.cornerOr(tokens.minHeight),
        PiscaTheme.motion.fastSpatial(),
    )
    val outset = tokens.ring + tokens.gap
    val ring = RoundedCornerShape(corner + outset)
    Box(
        modifier
            .then(if (selected) Modifier.border(tokens.ring, MaterialTheme.colorScheme.onSurface, ring) else Modifier)
            .padding(outset)
            .clip(RoundedCornerShape(corner))
            .then(fill)
            .heightIn(min = tokens.minHeight)
            .padding(PiscaSpacing.space3),
        content = content,
    )
}

@Composable
private fun BoxScope.ChoiceName(
    label: String,
    selected: Boolean,
    color: Color,
) {
    Text(
        label,
        // La coche garde sa place au-dessus du nom.
        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(top = PiscaComponentTokens.WaterChoice.check),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = if (selected) FontWeight.Bold else null,
        color = color,
    )
}
