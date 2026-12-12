package com.deskclock.app.weather

import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

/** Collection drives requests. Cancel collection to stop polling; retain one city's last result. */
internal class WeatherMonitor(
    locations: Flow<Coordinates?>,
    private val fetch: suspend (Coordinates) -> WeatherState,
    private val now: () -> Instant = Instant::now,
    private val pause: suspend (Long) -> Unit = { delay(it) },
) {
    private var cached = WeatherStatus()

    @OptIn(ExperimentalCoroutinesApi::class)
    val states: Flow<WeatherStatus> = locations.distinctUntilChanged().flatMapLatest { location ->
        flow {
            cached = cached.forLocation(location)
            emit(cached)
            if (location != null) {
                while (true) {
                    val updated = try {
                        val data = fetch(location)
                        cached = WeatherStatus(location, data, now())
                        true
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        cached = cached.copy(refreshFailed = true)
                        false
                    }
                    emit(cached)
                    pause(if (updated) 30 * 60_000L else 2 * 60_000L)
                }
            }
        }
    }
}
