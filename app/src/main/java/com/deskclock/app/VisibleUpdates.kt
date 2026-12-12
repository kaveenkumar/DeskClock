package com.deskclock.app

import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

/** collectAsStateWithLifecycle subscribes only while visible; stop the producer when it leaves. */
internal fun <T> Flow<T>.whileVisible(scope: CoroutineScope, initial: T): StateFlow<T> =
    stateIn(scope, SharingStarted.WhileSubscribed(stopTimeoutMillis = 0), initial)

internal fun secondTicker(): Flow<Instant> = flow {
    while (true) {
        val now = Instant.now()
        emit(now)
        delay((1_000L - now.nano / 1_000_000L).coerceAtLeast(1))
    }
}
