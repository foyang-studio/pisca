package tech.foyang.pisca.core.designsystem.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

/** Une destination de la [FloatingBar] : toujours une icône **et** un nom. */
@Immutable
public data class FloatingBarItem(
    val icon: ImageVector,
    val label: String,
)
