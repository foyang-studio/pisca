package tech.foyang.pisca.core.designsystem.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

/** Une entrée du menu de saisie : une icône et un verbe (« Nourri », « Mort »…). */
@Immutable
public data class QuickEntryItem(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
)
