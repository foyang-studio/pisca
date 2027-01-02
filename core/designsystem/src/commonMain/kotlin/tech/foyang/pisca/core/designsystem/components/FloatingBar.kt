package tech.foyang.pisca.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import kotlin.math.roundToInt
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
 * Ses couleurs sont celles de l'en-tête d'eau : elles suivent la palette, avec les mêmes contrastes vérifiés.
 *
 * Aucun nom n'est coupé : quand ils ne tiennent plus côte à côte, à cause de leur nombre, de la taille du texte ou d'un écran
 * étroit, ils passent sur deux rangées. [vertical], elle les empile, aussi large que le plus long en gras.
 *
 * Elle ne prend aucune marge du système : l'appelant la place.
 */
@Composable
public fun FloatingBar(
    items: List<FloatingBarItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
) {
    val tokens = PiscaComponentTokens.FloatingBar
    val water = PiscaTheme.scenery.header
    val width = if (vertical) Modifier.width(columnWidth(items)) else Modifier.widthIn(max = tokens.maxWidth).fillMaxWidth()
    BoxWithConstraints(modifier.then(width)) {
        val grid = BarGrid(items.size, if (vertical) 1 else columnsFor(items, maxWidth - tokens.inset * 2))
        val shape = (if (grid.rows > 1) tokens.stackedShape else tokens.shape).outline()
        val column by animateFloatAsState(grid.column(selected), PiscaTheme.motion.morph())
        val row by animateFloatAsState(grid.row(selected).toFloat(), PiscaTheme.motion.morph())
        Surface(
            shape = shape,
            color = water.top.copy(alpha = tokens.FILL_OPACITY),
            contentColor = water.content,
            shadowElevation = PiscaElevation.level3,
            border = BorderStroke(tokens.border, water.content.copy(alpha = tokens.BORDER_OPACITY)),
        ) {
            EqualCells(
                grid = grid,
                least = if (vertical) tokens.sideItemHeight else tokens.itemHeight,
                modifier =
                    Modifier
                        .padding(tokens.inset)
                        .selectableGroup()
                        .drawBehind {
                            val cell = Size(size.width / grid.columns, size.height / grid.rows)
                            val spot = shape.createOutline(cell, layoutDirection, this)
                            translate(column * cell.width, row * cell.height) { drawOutline(spot, water.bottom) }
                        },
            ) {
                items.forEachIndexed { index, item -> Destination(item, index == selected, shape) { onSelect(index) } }
            }
        }
    }
}

/** Où va chaque case. Une dernière rangée incomplète est centrée. */
private class BarGrid(
    private val count: Int,
    val columns: Int,
) {
    val rows: Int = (count + columns - 1) / columns

    fun row(index: Int): Int = index / columns

    fun column(index: Int): Float {
        val inRow = if (row(index) == rows - 1) count - columns * (rows - 1) else columns
        return index % columns + (columns - inRow) / 2f
    }
}

/** Le plus de colonnes possible sans couper un nom, mesuré en gras comme quand il est choisi. */
@Composable
private fun columnsFor(
    items: List<FloatingBarItem>,
    width: Dp,
): Int {
    val cell = widestLabel(items) + PiscaSpacing.space1 * 2
    return listOf(items.size, PiscaComponentTokens.FloatingBar.COLUMNS).firstOrNull { it <= items.size && cell * it <= width } ?: 1
}

/** La largeur de la barre verticale : ses coins ronds ne touchent aucun nom. */
@Composable
private fun columnWidth(items: List<FloatingBarItem>): Dp =
    widestLabel(items) + PiscaSpacing.space3 * 2 + PiscaComponentTokens.FloatingBar.inset * 2

@Composable
private fun widestLabel(items: List<FloatingBarItem>): Dp {
    val measurer = rememberTextMeasurer()
    val style = labelStyle(selected = true)
    return with(LocalDensity.current) { items.maxOf { measurer.measure(it.label, style, softWrap = false).size.width }.toDp() }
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
                .padding(horizontal = PiscaSpacing.space1, vertical = PiscaSpacing.space2),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(item.icon, contentDescription = null)
        Text(
            item.label,
            style = labelStyle(selected),
            textAlign = TextAlign.Center,
        )
    }
}

/** Sans l'espacement des petits textes : quatre noms tiennent sur une rangée à 360 dp, à leur taille normale. */
@Composable
private fun labelStyle(selected: Boolean): TextStyle {
    val label = MaterialTheme.typography.labelMedium
    return label.copy(letterSpacing = TextUnit.Unspecified, fontWeight = if (selected) FontWeight.Bold else label.fontWeight)
}

/** Des cases toutes de la taille de la plus haute : la pilule glisse alors sans changer de forme. */
@Composable
private fun EqualCells(
    grid: BarGrid,
    least: Dp,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content, modifier) { cells, constraints ->
        val width = constraints.maxWidth / grid.columns
        val height = maxOf(least.roundToPx(), cells.maxOfOrNull { it.maxIntrinsicHeight(width) } ?: 0)
        val placeables = cells.map { it.measure(Constraints.fixed(width, height)) }
        layout(constraints.maxWidth, height * grid.rows) {
            placeables.forEachIndexed { index, cell -> cell.place((grid.column(index) * width).roundToInt(), grid.row(index) * height) }
        }
    }
}
