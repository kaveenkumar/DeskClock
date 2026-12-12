package com.deskclock.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.deskclock.app.battery.BatteryState
import com.deskclock.app.battery.batteryFlow
import com.deskclock.app.settings.Settings
import com.deskclock.app.settings.SettingsData
import com.deskclock.app.weather.Place
import com.deskclock.app.weather.WeatherRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import com.deskclock.app.weather.Coordinates
import com.deskclock.app.weather.WeatherMonitor
import com.deskclock.app.weather.WeatherStatus
import java.time.Instant

class DeskClockViewModel(app: Application) : AndroidViewModel(app) {

    private val settings = Settings(app)
    private val weatherRepository = WeatherRepository()

    val settingsState: StateFlow<SettingsData> = settings.state

    private val weatherMonitor = WeatherMonitor(
        locations = settings.state.map { state ->
            state.latitude?.let { lat -> state.longitude?.let { lon -> Coordinates(lat, lon) } }
        },
        fetch = { location -> weatherRepository.fetch(location.latitude, location.longitude) },
    )
    val weather: StateFlow<WeatherStatus> = weatherMonitor.states
        .whileVisible(viewModelScope, WeatherStatus())

    val battery: StateFlow<BatteryState> = batteryFlow(app)
        .whileVisible(viewModelScope, BatteryState(percent = 0, charging = false, plugged = false))

    /** Wall-clock instants; the UI formats the phone's timezone without losing city timezone data. */
    val time: StateFlow<Instant> = secondTicker().whileVisible(viewModelScope, Instant.now())

    fun setLocation(place: Place) =
        settings.setLocation(place.latitude, place.longitude, place.displayName)

    fun setUse24h(use24h: Boolean) = settings.setUse24h(use24h)

    fun setDimMode(mode: com.deskclock.app.settings.DimMode) = settings.setDimMode(mode)

    fun setDimWindow(start: java.time.LocalTime, end: java.time.LocalTime) =
        settings.setDimWindow(start, end)

    fun setDimBrightness(brightness: Float) = settings.setDimBrightness(brightness)

    fun setBackground(mode: com.deskclock.app.settings.BackgroundMode) = settings.setBackground(mode)

    fun setBlink(mode: com.deskclock.app.settings.BlinkMode) = settings.setBlink(mode)

    fun setWeatherEffects(enabled: Boolean) = settings.setWeatherEffects(enabled)

    fun setClockFont(fontName: String) = settings.setClockFont(fontName)

    suspend fun searchCity(query: String): List<Place> = weatherRepository.geocode(query)
}
