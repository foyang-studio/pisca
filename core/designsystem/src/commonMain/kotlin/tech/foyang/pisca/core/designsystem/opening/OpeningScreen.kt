package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.BrandColorTokens
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens.Goutte
import tech.foyang.pisca.core.designsystem.tokens.PiscaLayout
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing
import tech.foyang.pisca.core.designsystem.type.rememberWordmarkFamily

/**
 * L'écran d'ouverture, second étage (ADR-004, identite.md §5) : concept A « Goutte ». Il ne lit aucune
 * horloge : [frame] et [timeMillis] viennent de l'hôte, qui lit celle du processus. Chaque image est donc une
 * fonction du temps, ce que les tests d'image exploitent. Les deux sont lus au dessin seulement, jamais en
 * composition : une image nouvelle ne recompose rien, elle redessine. Il se pose par-dessus Aujourd'hui, qu'il découvre
 * par un cercle parti du point du i (ou un fondu, en mouvement réduit et en lancement direct).
 *
 * Il n'écrit aucun texte à lui : le logotype, la signature et la version lui sont donnés.
 *
 * @param wordmark le logotype, « pısca » : un i sans point, la goutte d'or le remplace.
 * @param dotIndex la place du i dans [wordmark].
 * @param farmName le nom de la ferme ; vide avant le premier accueil, sans texte de remplacement.
 * @param onTap un toucher avance le dévoilement, dès que les données sont prêtes.
 */
@Composable
public fun OpeningScreen(
    timeline: OpeningTimeline,
    frame: () -> OpeningFrame,
    timeMillis: () -> Long,
    wordmark: String,
    dotIndex: Int,
    farmName: String,
    studio: String,
    tagline: String,
    versionText: String,
    contentDescription: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val letters = remember(wordmark) { wordmark.map { it.toString() } }
    val choreography =
        remember(timeline, dotIndex, letters.size) {
            GoutteChoreography(timeline.span, timeline.version == OpeningVersion.Short, dotIndex, letters.size)
        }
    val places = remember { Places() }
    val density = LocalDensity.current
    val risePx = MotionTokens.Splash.rise.toPx(density)
    val beat = remember(choreography, frame, risePx) { Beat(frame, choreography, risePx) }
    val currentTap by rememberUpdatedState(onTap)
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .reveal(frame, places)
                .pointerInput(Unit) { detectTapGestures { if (!frame().isRevealing) currentTap() } }
                // Le même geste au clavier (Entrée, Espace) et pour TalkBack (action de clic).
                .onKeyEvent { event ->
                    val tap = event.type == KeyEventType.KeyUp && (event.key == Key.Enter || event.key == Key.Spacebar)
                    if (tap && !frame().isRevealing) currentTap()
                    tap
                }.focusable()
                .clearAndSetSemantics {
                    this.contentDescription = contentDescription
                    role = Role.Image
                    onClick {
                        if (!frame().isRevealing) currentTap()
                        true
                    }
                },
    ) {
        val wordmarkSize = if (maxWidth >= PiscaLayout.breakpointMedium) WORDMARK_LARGE else MotionTokens.Splash.wordmark
        // Le logotype est un dessin, comme l'icône : il ne suit pas la taille du texte, et la goutte se pose sur son i.
        places.fontPx = wordmarkSize.toPx(Density(density.density, 1f))
        val iconPx = MotionTokens.Splash.icon.toPx(density)
        Box(
            Modifier.fillMaxSize().drawBehind {
                val anchors = places.anchors(MotionTokens.Splash.mark.toPx())
                with(places.drawing(size, iconPx)) {
                    if (beat.scene == OpeningScene.System || anchors == null) {
                        system()
                    } else if (beat.scene == OpeningScene.Static) {
                        still(anchors)
                    } else {
                        play(
                            choreography,
                            anchors.lifted(beat.letterLift(dotIndex)),
                            beat.u,
                            timeMillis(),
                            timeMillis() - timeline.relayMillis,
                            frame().holdMillis,
                        )
                    }
                }
            },
        )
        OpeningWordmark(letters, dotIndex, wordmarkSize, farmName, beat, places)
        OpeningFoot(studio, tagline, versionText, beat, Modifier.align(Alignment.BottomCenter))
    }
}

/** Le logotype lettre à lettre, le i laissé à la goutte, puis le nom de la ferme. */
@Composable
private fun OpeningWordmark(
    letters: List<String>,
    dotIndex: Int,
    wordmarkSize: TextUnit,
    farmName: String,
    beat: Beat,
    places: Places,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space6, Alignment.CenterVertically),
    ) {
        Box(Modifier.size(MotionTokens.Splash.mark).onPlaced { places.slot = it })
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
        ) {
            val style =
                TextStyle(
                    fontFamily = rememberWordmarkFamily(),
                    fontWeight = FontWeight.Bold,
                    fontSize = wordmarkSize,
                    lineHeight = wordmarkSize,
                    letterSpacing = MotionTokens.Splash.WORDMARK_TRACKING.em,
                    color = BrandColorTokens.foam,
                )
            val unscaled = Density(LocalDensity.current.density, 1f)
            CompositionLocalProvider(LocalDensity provides unscaled) {
                Row {
                    letters.forEachIndexed { j, letter ->
                        Text(
                            letter,
                            style = style,
                            modifier =
                                Modifier
                                    .then(if (j == dotIndex) Modifier.onPlaced { places.dotLetter = it } else Modifier)
                                    .graphicsLayer { beat.letter(this, j) },
                        )
                    }
                }
            }
            Text(
                farmName,
                style = MaterialTheme.typography.titleLarge,
                color = BrandColorTokens.foam,
                textAlign = TextAlign.Center,
                minLines = 1,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PiscaSpacing.space6)
                        .graphicsLayer { beat.details(this) },
            )
        }
    }
}

/** Le pied : le studio, la signature, et la version, qui arrive avec le nom de la ferme. */
@Composable
private fun OpeningFoot(
    studio: String,
    tagline: String,
    versionText: String,
    beat: Beat,
    modifier: Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(bottom = PiscaSpacing.space12),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1),
    ) {
        Text(studio, style = MaterialTheme.typography.labelSmall, color = BrandColorTokens.foam)
        // Centrée ligne à ligne, au pixel entier (voir PixelCenteredText). À 200 %, ses deux lignes gardent les marges.
        PixelCenteredText(
            tagline,
            style =
                MaterialTheme.typography.labelLarge.copy(
                    letterSpacing = MotionTokens.Splash.signatureTracking,
                    color = BrandColorTokens.foam,
                ),
            modifier = Modifier.padding(horizontal = PiscaSpacing.space6),
        )
        Text(
            versionText,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = PiscaTheme.numeric.clock.fontFeatureSettings),
            color = BrandColorTokens.foam,
            modifier =
                Modifier
                    .padding(top = PiscaSpacing.space2)
                    .graphicsLayer { beat.details(this) },
        )
    }
}

/**
 * Le dévoilement : un cercle découpé depuis le point du i, ou un fondu. La couche est rendue hors écran pour que
 * la découpe laisse voir l'écran du dessous.
 */
private fun Modifier.reveal(
    frame: () -> OpeningFrame,
    places: Places,
): Modifier =
    graphicsLayer {
        compositingStrategy = CompositingStrategy.Offscreen
        val now = frame()
        alpha = if (now.reveal == OpeningReveal.Fade) 1 - Easings.defaultEffects(now.revealProgress ?: 0f) else 1f
    }.drawWithContent {
        drawContent()
        val now = frame()
        val revealing = now.revealProgress ?: 0f
        val dot = places.anchors(MotionTokens.Splash.mark.toPx())?.dot
        if (now.reveal == OpeningReveal.Circle && revealing > 0f && dot != null) {
            val radius = size.farthestCorner(dot) * Easings.standardDefaultSpatial(revealing)
            drawCircle(Cutout, radius, dot, blendMode = BlendMode.Clear)
        }
    }.onPlaced { places.root = it }

/**
 * La chorégraphie lue à l'image courante : la scène et l'avancement [u], tirés de [frame] au moment du
 * dessin, et la montée des lettres en pixels.
 */
private class Beat(
    private val frame: () -> OpeningFrame,
    val choreography: GoutteChoreography,
    val risePx: Float,
) {
    val scene: OpeningScene get() = frame().scene

    /** Sous le dévoilement, l'ouverture vit encore, mais dans sa composition finale. */
    val u: Float get() = frame().let { if (it.isRevealing) 1f else it.progress }

    fun letterLift(index: Int): Float = choreography.wordmark.letterOffset(u, index) * risePx

    /** Une lettre du logotype ; la composition fixe garde tout visible, à sa place. */
    fun letter(
        layer: GraphicsLayerScope,
        index: Int,
    ) {
        val scene = scene
        if (scene == OpeningScene.System) layer.alpha = 0f
        if (scene == OpeningScene.Animated) {
            layer.alpha = choreography.wordmark.letterAlpha(u, index)
            layer.translationY = letterLift(index)
        }
    }

    /** Le nom de la ferme et la version : absents du splash système, ils arrivent après le logotype. */
    fun details(layer: GraphicsLayerScope) {
        val scene = scene
        if (scene == OpeningScene.System) layer.alpha = 0f
        if (scene == OpeningScene.Animated) {
            layer.alpha = choreography.wordmark.detailsAlpha(u)
            layer.translationY = choreography.wordmark.detailsOffset(u) * risePx
        }
    }
}

private fun Dp.toPx(density: Density): Float = with(density) { toPx() }

private fun TextUnit.toPx(density: Density): Float = with(density) { toPx() }

/** Le logotype sur grand écran (identite.md §5.3). */
private val WORDMARK_LARGE: TextUnit = MotionTokens.Splash.WORDMARK_SP_LARGE.sp

/** Les places mesurées de l'icône et du i, et le décor, gardés d'une image à l'autre. */
private class Places {
    var root: LayoutCoordinates? = null
    var slot: LayoutCoordinates? = null
    var dotLetter: LayoutCoordinates? = null
    var fontPx: Float = 0f
    private var drawing: GoutteDrawing? = null

    fun drawing(
        size: Size,
        iconPx: Float,
    ): GoutteDrawing {
        val current = drawing
        if (current != null && current.size == size && current.iconPx == iconPx) return current
        return GoutteDrawing(size, iconPx).also { drawing = it }
    }

    fun anchors(slotDiameter: Float): OpeningAnchors? {
        val root = root
        val slot = slot?.takeIf { it.isAttached }
        val letter = dotLetter?.takeIf { it.isAttached }
        if (root == null || slot == null || letter == null) return null
        val slotAt = root.localPositionOf(slot, Offset.Zero)
        val letterAt = root.localPositionOf(letter, Offset.Zero)
        return OpeningAnchors(
            slot = Offset(slotAt.x + slot.size.width / 2f, slotAt.y + slot.size.height / 2f),
            slotDiameter = slotDiameter,
            dot = Offset(letterAt.x + letter.size.width / 2f, letterAt.y + fontPx * Goutte.DOT_HEIGHT),
            dotSize = fontPx * Goutte.DOT_SIZE,
        )
    }
}
