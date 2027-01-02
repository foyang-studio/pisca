package tech.foyang.pisca.feature.bacs

import kotlinx.coroutines.CancellationException

/**
 * L'état lu par [read], ou [unreadable] si le stockage ne répond pas : [onFailure] reçoit alors la panne. Ses types vivent dans
 * `core:data`, que ce module ne voit pas.
 */
@Suppress("TooGenericExceptionCaught")
internal suspend fun <T> readState(
    unreadable: T,
    onFailure: (Throwable) -> Unit,
    read: suspend () -> T,
): T =
    try {
        read()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: Exception) {
        onFailure(failure)
        unreadable
    }
