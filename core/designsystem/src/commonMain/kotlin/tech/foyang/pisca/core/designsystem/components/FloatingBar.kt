package tech.foyang.pisca.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaElevation
import tech.foyang.pisca.core.designsystem.tokens.PiscaShapeToken
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * La barre de navigation (ADR-017, composants.md §17) : une pilule d'eau sombre, posée sur le contenu. La destination [selected]
 * a une pilule plus claire derrière son icône **et** son nom, en gras. Elle glisse d'une destination à l'autre (`fastSpatial`) ;
 * en mouvement réduit, elle change de place sans glisser.
 *
 * Ses couleurs sont celles de l'en-tête d'eau : elles suivent la palette, avec les mêmes contrastes vérifiés. Un texte très grossi
 * passe sur deux rangées : aucun nom n'est coupé.
 *
 * Elle ne prend aucune marge du système : l'appelant la place.
 */
@Composable
public fun FloatingBar(
    items: List<FloatingBarItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = PiscaComponentTokens.FloatingBar
    val water = PiscaTheme.scenery.header
    val columns = if (PiscaTheme.enlarged) minOf(tokens.COLUMNS, items.size) else items.size
    val stacked = items.size > columns || PiscaTheme.enlarged
    val shape = (if (stacked) tokens.stackedShape else tokens.shape).outline()
    val column by animateFloatAsState((selected % columns).toFloat(), PiscaTheme.motion.morph())
    val row by animateFloatAsState((selected / columns).toFloat(), PiscaTheme.motion.morph())
    Surface(
        modifier = modifier.widthIn(max = tokens.maxWidth).fillMaxWidth(),
        shape = shape,
        color = water.top.copy(alpha = tokens.FILL_OPACITY),
        contentColor = water.content,
        shadowElevation = PiscaElevation.level3,
        border = BorderStroke(tokens.border, water.content.copy(alpha = tokens.BORDER_OPACITY)),
    ) {
        EqualCells(
            columns = columns,
            modifier =
                Modifier
                    .padding(tokens.inset)
                    .selectableGroup()
                    .drawBehind {
                        val rows = (items.size + columns - 1) / columns
                        val cell = Size(size.width / columns, size.height / rows)
                        val spot = shape.createOutline(cell, layoutDirection, this)
                        translate(column * cell.width, row * cell.height) { drawOutline(spot, water.bottom) }
                    },
        ) {
            items.forEachIndexed { index, item -> Destination(item, index == selected, shape) { onSelect(index) } }
        }
    }
}

private fun PiscaShapeToken.outline(): Shape = radius?.let(::RoundedCornerShape) ?: CircleShape

/** Toute la case se touche, au moins 56 dp de haut. */
@Composable
private fun Destination(
    item: FloatingBarItem,
    selected: Boolean,
    shape: Shape,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .clip(shape)
                .selectable(selected = selected, role = Role.Tab, onClick = onClick)
                .padding(horizontal = PiscaSpacing.space2, vertical = PiscaSpacing.space1),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(item.icon, contentDescription = null)
        Text(
            item.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else null,
            textAlign = TextAlign.Center,
        )
    }
}

/** Des cases toutes de la taille de la plus haute : la pilule glisse alors sans changer de forme. */
@Composable
private fun EqualCells(
    columns: Int,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content, modifier) { cells, constraints ->
        val width = constraints.maxWidth / columns
        val least = PiscaComponentTokens.FloatingBar.itemHeight.roundToPx()
        val height = maxOf(least, cells.maxOfOrNull { it.maxIntrinsicHeight(width) } ?: 0)
        val placeables = cells.map { it.measure(Constraints.fixed(width, height)) }
        layout(constraints.maxWidth, height * ((cells.size + columns - 1) / columns)) {
            placeables.forEachIndexed { index, cell -> cell.place(index % columns * width, index / columns * height) }
        }
    }
}
