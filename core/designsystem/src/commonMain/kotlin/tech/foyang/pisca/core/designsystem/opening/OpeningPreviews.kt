package tech.foyang.pisca.core.designsystem.opening

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Density
import tech.foyang.pisca.core.designsystem.ConfiguredPiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.PiscaTypePairing
import tech.foyang.pisca.core.designsystem.tokens.TextScaleTokens

/**
 * Un instant de l'ouverture, sur l'horloge du processus : la version, le relais du splash système, l'instant
 * où les données sont prêtes et celui de l'image.
 */
internal enum class OpeningMoment(
    val version: OpeningVersion,
    val relayMillis: Long,
    val dataReadyAt: Long?,
    val now: Long,
    val firstLaunch: Boolean,
) {
    /** Le relais : l'écran Compose reprend exactement l'image du splash système. */
    SystemFrame(OpeningVersion.Long, RELAY, READY, RELAY - 1, firstLaunch = true),

    /** Les ondes partent, l'icône s'élève, le logotype monte. */
    Rising(OpeningVersion.Long, RELAY, READY, 1_966, firstLaunch = true),

    /** La goutte tombe vers le i. */
    Falling(OpeningVersion.Long, RELAY, READY, 2_684, firstLaunch = true),

    /** L'impact : les lettres voisines accusent le coup, une onde elliptique s'étale. */
    Impact(OpeningVersion.Long, RELAY, READY, 3_043, firstLaunch = true),

    /** La composition finale ; les données tardent : le sonar d'attente. */
    Holding(OpeningVersion.Long, RELAY, null, 3_750, firstLaunch = false),

    /** Le dévoilement d'Aujourd'hui, en cercle parti du point du i. */
    Revealing(OpeningVersion.Long, RELAY, READY, 3_440, firstLaunch = false),

    /** La version courte, à mi-course. */
    ShortMidway(OpeningVersion.Short, RELAY_SHORT, READY, 1_471, firstLaunch = false),

    /** Mouvement réduit : la composition finale, d'un coup. */
    Still(OpeningVersion.Static, RELAY_SHORT, null, 400, firstLaunch = false),
}

private const val RELAY = 350L
private const val RELAY_SHORT = 200L
private const val READY = 700L

internal class OpeningMomentProvider : PreviewParameterProvider<OpeningMoment> {
    override val values: Sequence<OpeningMoment> = OpeningMoment.entries.asSequence()
}

@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun OpeningPreview(
    @PreviewParameter(OpeningMomentProvider::class) moment: OpeningMoment,
) {
    val timeline = OpeningTimeline(moment.version, moment.relayMillis)
    val frame = timeline.frameAt(moment.now, moment.dataReadyAt)
    ConfiguredPiscaTheme(
        palette = PiscaPalette.Default,
        typePairing = PiscaTypePairing.Default,
        darkTheme = false,
        textScale = TextScaleTokens.DEFAULT,
        reducedMotion = moment.version == OpeningVersion.Static,
        dynamicSeed = null,
    ) {
        // Sous l'ouverture, Aujourd'hui : ici, sa seule surface.
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
            OpeningScreen(
                timeline = timeline,
                frame = { frame },
                timeMillis = { moment.now },
                wordmark = "pısca",
                dotIndex = 1,
                farmName = if (moment.firstLaunch) "" else "Audrey Aqua Fish",
                studio = "Foyang Studio",
                tagline = "UN STUDIO DE FOYANG TECH",
                versionText = "Version 0.1.0",
                contentDescription = "Pisca",
                onTap = {},
            )
        }
    }
}

/**
 * L'attente, texte à 200 % (ENF-5) : le nom de l'élevage, la signature et la version restent lisibles et
 * dans l'écran ; le logotype, dessiné, ne change pas.
 */
@Preview(widthDp = 360, heightDp = 780)
@Composable
internal fun OpeningLargestTextPreview() {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, TextScaleTokens.MAX_COMBINED)) {
        OpeningPreview(OpeningMoment.Holding)
    }
}
