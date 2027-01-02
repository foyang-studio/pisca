package tech.foyang.pisca.core.ui.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/** La place que la barre de navigation prend à gauche sur un grand écran (ADR-017) ; rien quand elle est en bas. */
public val LocalSideInset: ProvidableCompositionLocal<Dp> = compositionLocalOf { PiscaSpacing.space0 }

/** Laisse sa place à la barre de gauche. L'eau de l'en-tête, elle, passe dessous. */
@Composable
public fun Modifier.besideBar(): Modifier = padding(start = LocalSideInset.current)
