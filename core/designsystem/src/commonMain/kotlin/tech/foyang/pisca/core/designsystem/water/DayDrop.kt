package tech.foyang.pisca.core.designsystem.water

import androidx.compose.runtime.Immutable
import tech.foyang.pisca.core.designsystem.components.TaskState

/**
 * Une goutte de la journée : un moment et son état.
 *
 * @property time « 11 h », écrit sous la goutte.
 * @property spokenText « 11 heures, nourrir le bac 1, à faire maintenant ».
 */
@Immutable
public data class DayDrop(
    val time: String,
    val state: TaskState,
    val spokenText: String,
)
