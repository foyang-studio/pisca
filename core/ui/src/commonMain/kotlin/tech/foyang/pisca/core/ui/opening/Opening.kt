package tech.foyang.pisca.core.ui.opening

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
 * [clock] à chaque image et se retire de lui-même à la fin du dévoilement.
 *
 * @param version la version que la situation demande (longue, courte, aucune) ; le mouvement réduit du
 *   système la remplace par la version fixe.
 * @param dataReady les données du premier écran sont prêtes : sans elles, pas de dévoilement, mais une attente vivante.
 * @param farmName vide avant le premier accueil.
 * @param versionName la version de l'application (« 0.1.0 »).
 * @param clock les millisecondes écoulées depuis le lancement du processus. L'app passe celle de
 *   `core:platform` (R7), les tests celle de Compose.
 * @param onSeen appelé une fois, quand l'ouverture s'est terminée ou qu'un toucher l'a abrégée. Jamais pour
 *   [OpeningVersion.None], qui ne montre rien.
 * @param onGone appelé quand l'ouverture n'est plus à l'écran, quelle qu'en soit la raison : jouée, abrégée, inutile,
 *   ou déjà finie avant une recréation. Ce qui se règle sur elle (la couleur de l'heure) peut alors suivre l'app.
 */
@Composable
public fun Opening(
    version: OpeningVersion,
    dataReady: Boolean,
    farmName: String,
    versionName: String,
    modifier: Modifier = Modifier,
    clock: () -> Long,
    onSeen: () -> Unit = {},
    onGone: () -> Unit = {},
) {
    // L'état survit à la recréation de l'activité (rotation, passage clair/sombre) : l'ouverture reprend où
    // elle en était, et ne rejoue jamais une fois finie. Après la mort du processus, l'horloge repart de 0 :
    // un relais sauvé plus tard que maintenant est alors ignoré.
    var done by rememberSaveable { mutableStateOf(false) }
    if (done) {
        LaunchedEffect(Unit) { onGone() }
        return
    }
    val reduced = PiscaTheme.motion.reduced
    var relay by rememberSaveable { mutableStateOf<Long?>(null) }
    val timeline =
        remember(version, reduced) {
            val played = if (reduced && version != OpeningVersion.None) OpeningVersion.Static else version
            val start = clock()
            val kept = relay?.takeIf { it <= start } ?: start
            relay = kept
            OpeningTimeline(played, relayMillis = kept)
        }
    var now by remember { mutableLongStateOf(clock()) }
    var readyAt by rememberSaveable { mutableStateOf<Long?>(null) }
    var tapAt by rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(dataReady) {
        if (dataReady && readyAt == null) readyAt = clock()
    }
    // Seule la fin se lit en composition ; chaque image ne fait que redessiner l'écran d'ouverture.
    val finished by remember(timeline) { derivedStateOf { timeline.frameAt(now, readyAt, tapAt).isDone } }
    if (finished) {
        SideEffect {
            done = true
            if (version != OpeningVersion.None) onSeen()
        }
        return
    }
    LaunchedEffect(timeline) {
        while (true) withFrameMillis { now = clock() }
    }
    val wordmark = stringResource(Res.string.opening_wordmark)
    OpeningScreen(
        timeline = timeline,
        frame = { timeline.frameAt(now, readyAt, tapAt) },
        timeMillis = { now },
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
