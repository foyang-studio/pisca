package tech.foyang.pisca.app

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Les seuls répartiteurs nommés de l'app. Ils sont choisis ici, à la racine de l'assemblage, et
 * passés à ce qui en a besoin (la base, la portée de l'app) : partout ailleurs, ils sont injectés, et
 * les tests passent les leurs. La règle detekt `InjectDispatcher` vise ce cas ; l'assemblage est
 * justement l'endroit où l'on injecte.
 */
@Suppress("InjectDispatcher")
internal object AppDispatchers {
    /** Les lectures et écritures sur disque. */
    val io: CoroutineDispatcher = Dispatchers.IO

    /** Le calcul de l'app, hors du fil de l'interface. */
    val default: CoroutineDispatcher = Dispatchers.Default
}
