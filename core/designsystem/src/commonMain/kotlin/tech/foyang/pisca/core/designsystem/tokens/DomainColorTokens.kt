// GÉNÉRÉ par docs/02-design/outils/tokens.py depuis tokens.json : ne pas modifier à la main.
package tech.foyang.pisca.core.designsystem.tokens

import androidx.compose.ui.graphics.Color
import tech.foyang.pisca.core.designsystem.color.PiscaDomainColors
import tech.foyang.pisca.core.designsystem.color.PiscaDomainRole
import tech.foyang.pisca.core.designsystem.color.PiscaWaterColors

internal val domainLight: PiscaDomainColors =
    PiscaDomainColors(
        money =
            PiscaDomainRole(
                color = Color(0xFF664F0A),
                onColor = Color(0xFFFFFFFF),
                container = Color(0xFFFCDEAB),
                onContainer = Color(0xFF221B05),
            ),
        success =
            PiscaDomainRole(
                color = Color(0xFF1E6F44),
                onColor = Color(0xFFFFFFFF),
                container = Color(0xFFB8F3CB),
                onContainer = Color(0xFF0A2113),
            ),
        attention =
            PiscaDomainRole(
                color = Color(0xFFA13419),
                onColor = Color(0xFFFFFFFF),
                container = Color(0xFFFADBD0),
                onContainer = Color(0xFF340D07),
            ),
        water =
            PiscaWaterColors(
                color = Color(0xFF208883),
                band = Color(0xFF89D7D6),
                deep = Color(0xFF16514C),
            ),
    )

internal val domainDark: PiscaDomainColors =
    PiscaDomainColors(
        money =
            PiscaDomainRole(
                color = Color(0xFFF4BD48),
                onColor = Color(0xFF3B2F08),
                container = Color(0xFF57440A),
                onContainer = Color(0xFFFCDEAB),
            ),
        success =
            PiscaDomainRole(
                color = Color(0xFF92DAAB),
                onColor = Color(0xFF123923),
                container = Color(0xFF195333),
                onContainer = Color(0xFFB8F3CB),
            ),
        attention =
            PiscaDomainRole(
                color = Color(0xFFF8B49D),
                onColor = Color(0xFF57180D),
                container = Color(0xFF7C2412),
                onContainer = Color(0xFFFADBD0),
            ),
        water =
            PiscaWaterColors(
                color = Color(0xFF208883),
                band = Color(0xFF5ABEBC),
                deep = Color(0xFF113834),
            ),
    )

/** Couleurs du monogramme et du logotype : fixes dans toutes les palettes et les deux modes. */
internal object BrandColorTokens {
    val mark: Color = Color(0xFFA13419)
    val onMark: Color = Color(0xFFFEF9EF)
    val gold: Color = Color(0xFFF4BD48)
    val deepWater: Color = Color(0xFF113834)
    val water: Color = Color(0xFF208883)
    val foam: Color = Color(0xFFB4F0F0)
    val fishShadow: Color = Color(0xFF04110F)
    val fishFin: Color = Color(0xFF0B2521)
    val fishEdge: Color = Color(0xFF0F302D)
    val fishBack: Color = Color(0xFF1B6C67)
    val fishBarbel: Color = Color(0xFF5ABEBC)
}
