package tech.foyang.pisca.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import tech.foyang.pisca.core.designsystem.color.rememberWallpaperSeed

/**
 * La couleur source du fond d'écran, que la palette Dynamique suit (Android 12 et plus), ou `null` :
 * la pastille Dynamique de [PaletteSwatchGroup] est alors indisponible.
 */
@Composable
public fun rememberDynamicPaletteSeed(): Color? = rememberWallpaperSeed()
