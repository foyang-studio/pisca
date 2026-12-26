package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import kotlin.math.ceil

/**
 * Un texte dont chaque ligne est centrée à un pixel entier. Le centrage de `Text` place une ligne au demi-pixel
 * selon sa largeur ; ici le décalage est calculé sur la largeur arrondie au pixel supérieur, puis tronqué : le
 * bord gauche de chaque ligne tombe sur un pixel entier, et l'image ne dépend plus des fractions de la mesure.
 */
@Composable
internal fun PixelCenteredText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val width = constraints.maxWidth
        val layout = remember(text, style, width) { measurer.measure(text, style, constraints = Constraints(maxWidth = width)) }
        val height = with(LocalDensity.current) { layout.size.height.toDp() }
        Canvas(Modifier.fillMaxWidth().height(height).semantics { this.text = AnnotatedString(text) }) {
            for (line in 0 until layout.lineCount) {
                val left = layout.getLineLeft(line)
                val lineWidth = ceil(layout.getLineRight(line) - left).toInt()
                val offset = (size.width.toInt() - lineWidth) / 2
                clipRect(top = layout.getLineTop(line), bottom = layout.getLineBottom(line)) {
                    translate(left = offset - left) { drawText(layout) }
                }
            }
        }
    }
}
