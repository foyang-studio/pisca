package tech.foyang.pisca.app

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import tech.foyang.pisca.core.domain.welcome.ResolveStart
import tech.foyang.pisca.core.domain.welcome.StartDestination

/**
 * Ce qui passe avant la porte ([ResolveStart]) : une base plus récente que l'app est refusée sans être ouverte, donc sans
 * plantage ni perte (`tests.md` §2.5). [resolveStart] n'est demandé qu'ensuite, car il lit la base.
 */
internal class StartGate(
    private val newerDatabase: () -> Boolean,
    private val io: CoroutineDispatcher,
    private val resolveStart: () -> ResolveStart,
) {
    val destination: Flow<StartDestination> =
        flow {
            if (withContext(io) { newerDatabase() }) emit(StartDestination.NewerData) else emitAll(resolveStart().destination)
        }
}
