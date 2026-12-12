package com.deskclock.app.weather

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CitySearchState(
    val query: String = "",
    val results: List<Place> = emptyList(),
    val searching: Boolean = false,
    val searched: Boolean = false,
    val failed: Boolean = false,
)

/** Used on the UI thread. Both cancellation and a generation guard protect result publication. */
internal class CitySearch(
    private val scope: CoroutineScope,
    private val search: suspend (String) -> List<Place>,
) {
    private val mutable = MutableStateFlow(CitySearchState())
    val state: StateFlow<CitySearchState> = mutable
    private var generation = 0L
    private var job: Job? = null

    fun setQuery(query: String) {
        generation++
        job?.cancel()
        mutable.value = CitySearchState(query = query)
    }

    fun submit() {
        val query = state.value.query.trim()
        if (query.isEmpty()) return
        val request = ++generation
        job?.cancel()
        mutable.value = state.value.copy(results = emptyList(), searching = true, searched = false, failed = false)
        job = scope.launch {
            try {
                val results = search(query)
                if (request == generation) {
                    mutable.value = state.value.copy(results = results, searching = false, searched = true)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (request == generation) {
                    mutable.value = state.value.copy(results = emptyList(), searching = false, searched = true, failed = true)
                }
            }
        }
    }
}
