package com.deskclock.app

import com.deskclock.app.weather.*
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test

class AsyncUpdatesTest {
    @Test fun visibleProducerStartsAndStopsWithItsCollectors() = runBlocking {
        withTimeout(5_000) {
            val scope = CoroutineScope(coroutineContext + Job())
            val started = Channel<Int>(Channel.UNLIMITED)
            val stopped = Channel<Int>(Channel.UNLIMITED)
            var count = 0
            try {
                val source = flow {
                    val iteration = ++count
                    started.send(iteration)
                    try { emit(iteration); awaitCancellation() }
                    finally { stopped.send(iteration) }
                }.whileVisible(scope, 0)
                yield()
                assertTrue(started.tryReceive().isFailure)
                val first = launch { source.collect() }
                assertEquals(1, started.receive())
                first.cancelAndJoin()
                assertEquals(1, stopped.receive())
                val second = launch { source.collect() }
                assertEquals(2, started.receive())
                second.cancelAndJoin()
                assertEquals(2, stopped.receive())
                assertTrue(started.tryReceive().isFailure)
            } finally { scope.cancel() }
        }
    }

    @Test fun newCityDropsOldDataEvenWhenItsFetchFails() = runBlocking {
        withTimeout(5_000) {
            val a = Coordinates(48.1, 11.5); val b = Coordinates(12.9, 77.6)
            val locations = MutableStateFlow<Coordinates?>(a)
            val events = Channel<WeatherStatus>(Channel.UNLIMITED)
            val monitor = WeatherMonitor(locations, { if (it == a) sampleWeather() else throw IOException() },
                pause = { awaitCancellation() })
            val job = launch { monitor.states.collect { events.send(it) } }
            try {
                assertNull(events.receive().data)
                assertNotNull(events.receive().data)
                locations.value = b
                val loading = events.receive()
                assertEquals(b, loading.location); assertNull(loading.data)
                val failed = events.receive()
                assertEquals(b, failed.location); assertNull(failed.data); assertTrue(failed.refreshFailed)
            } finally { job.cancelAndJoin() }
        }
    }

    @Test fun failedRefreshRetainsSameCityWithFailureAndRetryInterval() = runBlocking {
        withTimeout(5_000) {
            val events = Channel<WeatherStatus>(Channel.UNLIMITED)
            val waits = Channel<Long>(Channel.UNLIMITED)
            val resume = Channel<Unit>()
            var calls = 0
            val now = Instant.parse("2026-11-05T14:01:00Z")
            val monitor = WeatherMonitor(flowOf(Coordinates(12.9, 77.6)),
                { if (++calls == 1) sampleWeather() else throw IOException() }, { now },
                pause = { waits.send(it); resume.receive() })
            val job = launch { monitor.states.collect { events.send(it) } }
            try {
                events.receive()
                val good = events.receive()
                assertEquals(1_800_000L, waits.receive())
                resume.send(Unit)
                val failed = events.receive()
                assertEquals(good.data, failed.data)
                assertEquals(good.receivedAt, failed.receivedAt)
                assertTrue(failed.refreshFailed)
                assertEquals(120_000L, waits.receive())
            } finally { job.cancelAndJoin() }
        }
    }

    @Test fun cancellingWeatherDoesNotPublishAnOfflineError() = runBlocking {
        withTimeout(5_000) {
            val fetching = CompletableDeferred<Unit>()
            val events = Channel<WeatherStatus>(Channel.UNLIMITED)
            val monitor = WeatherMonitor(flowOf(Coordinates(1.0, 2.0)), { fetching.complete(Unit); awaitCancellation() })
            val job = launch { monitor.states.collect { events.send(it) } }
            fetching.await()
            assertFalse(events.receive().refreshFailed)
            job.cancelAndJoin()
            assertTrue(events.tryReceive().isFailure)
        }
    }

    @Test fun olderSearchCannotOverwriteNewerOrReappearAfterSelection() = runBlocking {
        withTimeout(5_000) {
            val pending = mutableMapOf<String, CompletableDeferred<List<Place>>>()
            val begun = Channel<String>(Channel.UNLIMITED)
            val citySearch = CitySearch(this) { query ->
                val result = CompletableDeferred<List<Place>>()
                pending[query] = result
                begun.send(query)
                // Deliberately non-cooperative fake proves the guard, not just cancellation.
                withContext(NonCancellable) { result.await() }
            }
            val old = Place("Old", null, null, 1.0, 2.0)
            val recent = Place("New", null, null, 3.0, 4.0)
            citySearch.setQuery("old"); citySearch.submit(); assertEquals("old", begun.receive())
            citySearch.setQuery("new"); citySearch.submit(); assertEquals("new", begun.receive())
            pending.getValue("new").complete(listOf(recent))
            citySearch.state.first { it.results == listOf(recent) }
            pending.getValue("old").complete(listOf(old))
            yield(); yield()
            assertEquals(listOf(recent), citySearch.state.value.results)
            citySearch.setQuery("third"); citySearch.submit(); assertEquals("third", begun.receive())
            citySearch.setQuery("") // user selected a city; invalidate outstanding work
            pending.getValue("third").complete(listOf(old))
            yield(); yield()
            assertTrue(citySearch.state.value.results.isEmpty())
            assertFalse(citySearch.state.value.searching)
        }
    }

    @Test fun searchFailureIsDistinctFromNoMatches() = runBlocking {
        withTimeout(5_000) {
            val citySearch = CitySearch(this) { if (it == "fail") throw IOException() else emptyList() }
            citySearch.setQuery("fail"); citySearch.submit()
            assertTrue(citySearch.state.first { it.searched }.failed)
            citySearch.setQuery("unknown"); citySearch.submit()
            assertFalse(citySearch.state.first { it.searched }.failed)
        }
    }
}
