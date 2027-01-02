package tech.foyang.pisca.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.core.model.TankId
import tech.foyang.pisca.core.ui.screen.WindowFold

/**
 * La liste des bacs et une fiche, côte à côte sur un grand écran (ADR-017).
 *
 * Tant qu'aucun bac n'est choisi, la fiche est celle du premier. Elle n'entre pas dans la pile : en repliant l'appareil, on
 * retrouve la liste, et non un bac qu'on n'a pas ouvert.
 *
 * @property beside vrai si la fenêtre a la place des deux.
 */
@Stable
internal class TankPanes(
    val beside: Boolean,
    val fold: WindowFold? = null,
    private val first: MutableState<String?> = mutableStateOf(null),
) {
    fun noteFirst(tank: TankId?) {
        first.value = tank?.value
    }

    /** Les écrans de [destination] à garder en vie : ceux de la pile, et la fiche ouverte d'office. */
    fun routesOf(
        stack: RouteStack,
        destination: Destination,
    ): List<Route> {
        val routes = stack.routesOf(destination)
        val first = first.value?.let(TankId::of)
        return if (beside && first != null && routes.singleOrNull() == Route.Tanks) routes + Route.TankDetail(first) else routes
    }

    /** Le bac dont la fiche est à côté de la liste, même quand une autre destination les cache. */
    fun sheetOf(stack: RouteStack): TankId? = if (beside) (routesOf(stack, Destination.Tanks).last() as? Route.TankDetail)?.tankId else null

    /** Ouvre la fiche de [tank], à la place de celle qui était à côté de la liste. Une saisie en attente passe d'abord. */
    fun choose(
        stack: RouteStack,
        tank: TankId,
    ) {
        val sheet = Route.TankDetail(tank)
        if (stack.top == sheet) return
        stack.open(Route.Tanks)
        if (stack.leaving == null) stack.open(sheet)
    }

    /** Rien entre la liste et la fiche : il n'y a pas d'écran où la fiche ramènerait. */
    fun together(stack: RouteStack): Boolean = sheetOf(stack) != null && stack.routesOf(Destination.Tanks).size <= 2

    /** L'appareil est posé à plat : la liste est dans la moitié haute, la fiche dans la moitié basse. */
    val stacked: Boolean get() = beside && fold?.vertical == false

    /** La pliure des deux côtés de laquelle un écran s'étale, s'il y en a une et que la place suffit. */
    val across: WindowFold? get() = fold.takeIf { beside }

    /** La loupe et le « ? » ne sont qu'une fois à l'écran, en haut à droite : sur la fiche quand elle est à droite de la liste. */
    fun listHasIcons(stack: RouteStack): Boolean = stacked || sheetOf(stack) == null

    /** Bacs est à l'écran. */
    fun showsTanks(stack: RouteStack): Boolean =
        beside && stack.current == Destination.Tanks && (stack.top == Route.Tanks || stack.top is Route.TankDetail)

    /** L'écran se sert des deux côtés de la pliure : Bacs et Ma ferme. */
    fun spread(stack: RouteStack): Boolean = showsTanks(stack) || (across != null && stack.top == Route.Settings)
}

@Composable
internal fun rememberTankPanes(window: WindowShape): TankPanes {
    val first = rememberSaveable { mutableStateOf<String?>(null) }
    // Un texte très grossi a besoin de toute la largeur ; sur une pliure, chaque écran prend alors un côté.
    val beside = window.twoPanes && !PiscaTheme.enlarged
    return remember(beside, window.fold, first) { TankPanes(beside, window.fold, first) }
}
