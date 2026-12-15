package tech.foyang.pisca.core.ui.opening

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.opening.OpeningScreen
import tech.foyang.pisca.core.designsystem.opening.OpeningTimeline
import tech.foyang.pisca.core.designsystem.opening.OpeningVersion
import tech.foyang.pisca.core.ui.resources.Res
import tech.foyang.pisca.core.ui.resources.opening_name
import tech.foyang.pisca.core.ui.resources.opening_studio
import tech.foyang.pisca.core.ui.resources.opening_tagline
import tech.foyang.pisca.core.ui.resources.opening_version
import tech.foyang.pisca.core.ui.resources.opening_wordmark

/**
 * L'écran d'ouverture, second étage (ADR-004), posé par `composeApp` par-dessus le premier écran. Il lit
 * l'horloge du processus à chaque image et se retire de lui-même à la fin du dévoilement.
 *
 * @param version la version que la situation demande (longue, courte, aucune) ; le mouvement réduit du
 *   système la remplace par la version fixe.
 * @param dataReady les données du premier écran sont prêtes : sans elles, pas de dévoilement, mais une attente vivante.
 * @param farmName vide avant le premier accueil.
 * @param versionName la version de l'application (« 0.1.0 »).
 */
@Composable
public fun Opening(
    version: OpeningVersion,
    dataReady: Boolean,
    farmName: String,
    versionName: String,
    modifier: Modifier = Modifier,
) {
    Opening(version, dataReady, farmName, versionName, modifier, clock = ::processUptimeMillis)
}

/** La même, sur une horloge donnée : les tests y passent l'horloge de Compose (R7). */
@Composable
internal fun Opening(
    version: OpeningVersion,
    dataReady: Boolean,
    farmName: String,
    versionName: String,
    modifier: Modifier,
    clock: () -> Long,
) {
    val reduced = PiscaTheme.motion.reduced
    val timeline =
        remember(version, reduced) {
            val played = if (reduced && version != OpeningVersion.None) OpeningVersion.Static else version
            OpeningTimeline(played, relayMillis = clock())
        }
    var now by remember { mutableLongStateOf(timeline.relayMillis) }
    var readyAt by remember { mutableStateOf<Long?>(null) }
    var tapAt by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(dataReady) {
        if (dataReady && readyAt == null) readyAt = clock()
    }
    val frame = timeline.frameAt(now, readyAt, tapAt)
    if (frame.isDone) return
    LaunchedEffect(timeline) {
        while (true) withFrameMillis { now = clock() }
    }
    val wordmark = stringResource(Res.string.opening_wordmark)
    OpeningScreen(
        timeline = timeline,
        frame = frame,
        timeMillis = now,
        wordmark = wordmark,
        dotIndex = wordmark.indexOf(DOTLESS_I).coerceAtLeast(0),
        farmName = farmName,
        studio = stringResource(Res.string.opening_studio),
        tagline = stringResource(Res.string.opening_tagline),
        versionText = stringResource(Res.string.opening_version, versionName),
        contentDescription = stringResource(Res.string.opening_name),
        onTap = { if (tapAt == null) tapAt = clock() },
        modifier = modifier,
    )
}

/** Le i sans point du logotype : la goutte d'or se pose au-dessus. */
private const val DOTLESS_I = 'ı'
