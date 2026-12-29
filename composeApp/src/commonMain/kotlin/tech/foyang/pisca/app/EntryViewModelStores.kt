package tech.foyang.pisca.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntryDecorator
import tech.foyang.pisca.core.model.Route

/**
 * Un magasin de ViewModels par écran ouvert, destinations cachées comprises. Porté par l'activité (lui-même un ViewModel),
 * il survit à sa recréation ; chaque magasin est vidé quand son écran se ferme.
 */
internal class EntryViewModelStores : ViewModel() {
    private val owners = mutableMapOf<Any, ViewModelStoreOwner>()

    fun owner(key: Any): ViewModelStoreOwner =
        owners.getOrPut(key) {
            object : ViewModelStoreOwner {
                override val viewModelStore = ViewModelStore()
            }
        }

    fun clear(key: Any) {
        owners.remove(key)?.viewModelStore?.clear()
    }

    override fun onCleared() {
        owners.values.forEach { it.viewModelStore.clear() }
        owners.clear()
    }
}

/**
 * Donne à chaque écran ses propres ViewModels, détruits quand on le quitte : la Recherche rouverte repart
 * d'un champ vide.
 *
 * `if (key !in stack)` est une **précaution**, qu'aucun test ne garde : avec Navigation 3 1.2.0, la recréation de
 * l'activité n'annonce pas la fin des écrans (`RecreationTest` passe sans elle, vérifié en M1e). Si une version
 * l'annonçait, un écran encore dans [stack] garderait ses ViewModels.
 */
@Composable
internal fun rememberEntryViewModels(stack: RouteStack): NavEntryDecorator<Route> {
    val stores = viewModel { EntryViewModelStores() }
    return remember(stores, stack) {
        NavEntryDecorator(
            onPop = { key -> if (key !in stack) stores.clear(key) },
            decorate = { entry ->
                CompositionLocalProvider(LocalViewModelStoreOwner provides stores.owner(entry.contentKey)) { entry.Content() }
            },
        )
    }
}
