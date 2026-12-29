package tech.foyang.pisca.core.designsystem.color

import androidx.compose.ui.graphics.Color
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import tech.foyang.pisca.core.designsystem.tokens.RampName
import tech.foyang.pisca.core.designsystem.tokens.TokenFixtures
import tech.foyang.pisca.core.designsystem.tokens.colorOf
import tech.foyang.pisca.core.designsystem.tokens.sceneryFromRamp
import tech.foyang.pisca.core.designsystem.tokens.schemeFromRamps
import tech.foyang.pisca.core.designsystem.tokens.sharedErrorRamp
import tech.foyang.pisca.core.designsystem.tokens.sharedTertiaryRamp
import tech.foyang.pisca.core.designsystem.tokens.staticColorScheme
import tech.foyang.pisca.core.designsystem.tokens.staticScenery
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Le générateur porté en Kotlin rend exactement les couleurs de tokens.py (tokens.md §2.4). */
class ColorParityTest {
    private val roles =
        TokenFixtures.dynamicSamples
            .first()
            .light.keys

    @Test
    fun `la table des rôles reconstruit chaque palette statique`() {
        TokenFixtures.staticRamps.forEach { (palette, ramps) ->
            listOf(false, true).forEach { dark ->
                val rebuilt =
                    schemeFromRamps(dark) { ramp, tone ->
                        when (ramp) {
                            RampName.Tertiary -> sharedTertiaryRamp.getValue(tone)
                            RampName.Error -> sharedErrorRamp.getValue(tone)
                            else -> ramps.getValue(ramp).getValue(tone)
                        }
                    }
                val expected = staticColorScheme(palette, dark)
                val scenery = staticScenery(palette, dark)
                val ramp = TokenFixtures.sceneryRamps.getValue(palette)
                val tankRamp = TokenFixtures.tankWaterRamps.getValue(palette)
                val water = sceneryFromRamp(dark, ramp::getValue, tankRamp::getValue)
                roles.forEach { role ->
                    assertEquals(
                        colorOf(expected, domainColors(dark), scenery, role),
                        colorOf(rebuilt, domainColors(dark), water, role),
                        "$palette, sombre=$dark, $role",
                    )
                }
            }
        }
    }

    @Test
    fun `la Dynamique rend les couleurs de tokens py pour chaque couleur source`() {
        TokenFixtures.dynamicSamples.forEach { sample ->
            listOf(false to sample.light, true to sample.dark).forEach { (dark, expected) ->
                val scheme = dynamicColorScheme(sample.seed, dark)
                val scenery = dynamicScenery(sample.seed, dark)
                expected.forEach { (role, color) ->
                    assertEquals(
                        hex(color),
                        hex(colorOf(scheme, domainColors(dark), scenery, role)),
                        "source ${hex(sample.seed)}, sombre=$dark, $role",
                    )
                }
            }
        }
    }

    @Test
    fun `la Dynamique tient chaque seuil de contraste sur tout le cercle des teintes`() {
        var pairs = 0
        (0 until FULL_TURN step HUE_STEP).forEach { hue ->
            SWEEP_CHROMAS.forEach { chroma ->
                listOf(false, true).forEach { dark ->
                    val scheme = dynamicColorScheme(hue = radians(hue.toDouble()), chroma = chroma, dark = dark)
                    val scenery = dynamicScenery(hue = radians(hue.toDouble()), chroma = chroma, dark = dark)
                    TokenFixtures.contrastChecks.forEach { check ->
                        val ratio =
                            contrast(
                                colorOf(scheme, domainColors(dark), scenery, check.foreground),
                                colorOf(scheme, domainColors(dark), scenery, check.background),
                            )
                        pairs++
                        assertTrue(
                            ratio >= check.minimum,
                            "teinte $hue°, chroma $chroma, sombre=$dark : ${check.foreground} sur ${check.background} = $ratio < ${check.minimum}",
                        )
                    }
                }
            }
        }
        assertEquals(SWEEP_HUES * SWEEP_CHROMAS.size * 2 * TokenFixtures.contrastChecks.size, pairs)
    }

    @Test
    fun `la Dynamique sans couleur source applique la palette par défaut`() {
        listOf(false, true).forEach { dark ->
            assertEquals(staticColorScheme(PiscaPalette.Default, dark), resolveColorScheme(PiscaPalette.Dynamic, dark, dynamicSeed = null))
            assertEquals(staticScenery(PiscaPalette.Default, dark), resolveScenery(PiscaPalette.Dynamic, dark, dynamicSeed = null))
        }
    }

    @Test
    fun `une palette statique ignore la couleur source`() {
        val seed = TokenFixtures.dynamicSamples.first().seed
        assertEquals(staticColorScheme(PiscaPalette.Lagune, false), resolveColorScheme(PiscaPalette.Lagune, false, seed))
        assertEquals(staticScenery(PiscaPalette.Lagune, false), resolveScenery(PiscaPalette.Lagune, false, seed))
    }

    @Test
    fun `la Dynamique suit la couleur source`() {
        val sample = TokenFixtures.dynamicSamples.first()
        val primary = resolveColorScheme(PiscaPalette.Dynamic, false, sample.seed).primary
        assertEquals(hex(sample.light.getValue("primary")), hex(primary))
        val water = resolveScenery(PiscaPalette.Dynamic, false, sample.seed).header.bottom
        assertEquals(hex(sample.light.getValue("header.bottom")), hex(water))
    }

    @Test
    fun `chaque palette a son eau, en clair et en sombre`() {
        val seed = TokenFixtures.dynamicSamples.first().seed
        listOf(false, true).forEach { dark ->
            val waters = PiscaPalette.entries.map { resolveScenery(it, dark, seed).header }
            assertEquals(PiscaPalette.entries.size, waters.toSet().size, "sombre=$dark : $waters")
        }
    }

    /** Décision du fondateur : en terre cuite, l'eau des bacs paraissait boueuse. L'en-tête, lui, reste terre cuite. */
    @Test
    fun `en Argile, l'eau des bacs reste celle d'Eau profonde`() {
        listOf(false, true).forEach { dark ->
            val clay = staticScenery(PiscaPalette.Argile, dark)
            val deep = staticScenery(PiscaPalette.EauProfonde, dark)
            assertEquals(deep.tank, clay.tank, "sombre=$dark")
            assertEquals(deep.tankOnWater, clay.tankOnWater, "sombre=$dark")
            assertTrue(deep.header != clay.header, "sombre=$dark")
        }
    }

    private fun hex(color: Color): String = color.channels().joinToString("") { (it * CHANNEL).toInt().toString(HEX).padStart(2, '0') }

    private fun luminance(color: Color): Double {
        val (r, g, b) = color.channels().map(::srgbToLinear)
        return LUM_R * r + LUM_G * g + LUM_B * b
    }

    private fun contrast(
        a: Color,
        b: Color,
    ): Double {
        val (high, low) = listOf(luminance(a), luminance(b)).sortedDescending()
        return (high + FLARE) / (low + FLARE)
    }

    private companion object {
        const val FULL_TURN = 360
        const val HUE_STEP = 15
        const val SWEEP_HUES = FULL_TURN / HUE_STEP
        val SWEEP_CHROMAS = listOf(0.06, 0.16)
        const val CHANNEL = 255.0
        const val HEX = 16
        const val LUM_R = 0.2126
        const val LUM_G = 0.7152
        const val LUM_B = 0.0722
        const val FLARE = 0.05
    }
}
