package tech.foyang.pisca.feature.bacs

import androidx.compose.foundation.lazy.LazyListLayoutInfo
import tech.foyang.pisca.core.model.TankId
import kotlin.math.abs

/** Le bac le plus proche du milieu de ce qu'on voit de la liste : le seul dont l'eau vit. `null` s'il n'y en a aucun. */
internal fun LazyListLayoutInfo.centralTank(): TankId? {
    val middle = (viewportStartOffset + viewportEndOffset) / 2
    return visibleItemsInfo
        .mapNotNull { item -> (item.key as? String)?.let { TankId.of(it) to abs(item.offset + item.size / 2 - middle) } }
        .minByOrNull { it.second }
        ?.first
}
