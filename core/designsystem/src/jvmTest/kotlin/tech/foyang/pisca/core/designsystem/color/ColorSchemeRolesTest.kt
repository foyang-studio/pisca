package tech.foyang.pisca.core.designsystem.color

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import tech.foyang.pisca.core.designsystem.tokens.PiscaPalette
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Aucun rôle du thème ne garde la couleur de Material, qui est un violet : le premier essai sur téléphone montrait un
 * fond rose lavande. Les rôles sont lus sur la classe elle-même : un rôle que Material ajouterait est contrôlé d'office.
 */
class ColorSchemeRolesTest {
    @Test
    fun `chaque rôle est rempli par nos tokens, dans les cinq palettes, en clair et en sombre`() {
        assertTrue(roles.size >= MATERIAL_ROLES, "trop peu de rôles lus : ${roles.keys}")
        val left =
            schemes().flatMap { (name, ours, material) ->
                roles.filterValues { role -> role(ours) == role(material) && role(ours) !in NEUTRAL }.keys.map { "$name : $it" }
            }
        assertEquals(emptyList(), left, "rôles laissés à la couleur de Material")
    }

    @Test
    fun `le fond d'un écran est sa surface`() =
        schemes().forEach { (name, ours, _) ->
            assertEquals(ours.surface, ours.background, name)
            assertEquals(ours.onSurface, ours.onBackground, name)
        }

    /** Nos dix schémas, chacun avec celui de Material dans le même mode. */
    private fun schemes(): List<Triple<String, ColorScheme, ColorScheme>> =
        PiscaPalette.entries.flatMap { palette ->
            listOf(false to lightColorScheme(), true to darkColorScheme()).map { (dark, material) ->
                Triple("$palette ${if (dark) "sombre" else "clair"}", resolveColorScheme(palette, dark, Color(SEED)), material)
            }
        }

    /** Chaque couleur de [ColorScheme], par son nom. Kotlin ajoute un suffixe aux accès d'une classe valeur. */
    private val roles: Map<String, (ColorScheme) -> Color> =
        ColorScheme::class.java.methods
            .filter { it.name.startsWith("get") && "-" in it.name && it.returnType == Long::class.javaPrimitiveType }
            .associate { method ->
                method.name.removePrefix("get").substringBefore("-") to { scheme -> Color((method.invoke(scheme) as Long).toULong()) }
            }

    private companion object {
        /** Material 3 en a 48 à ce jour. */
        const val MATERIAL_ROLES = 48

        /** Un fond d'écran vert. Un violet donnerait par hasard des tons de Material, lui-même tiré d'un violet. */
        const val SEED = 0xFF2E7D32

        /** Le blanc et le noir purs sont les mêmes chez tous : un texte sur bouton plein, le voile d'un dialogue. */
        val NEUTRAL = setOf(Color.White, Color.Black)
    }
}
