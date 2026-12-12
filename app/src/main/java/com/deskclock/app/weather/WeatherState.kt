package com.deskclock.app.weather

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

enum class WeatherKind { CLEAR, PARTLY, CLOUDY, FOG, RAIN, SNOW, THUNDER }

data class Coordinates(val latitude: Double, val longitude: Double)

data class WeatherState(
    val temperatureC: Double,
    val kind: WeatherKind,
    val zone: ZoneId,
    val forecastDate: LocalDate,
    /** API observation time, rather than the time at which the request completed. */
    val observedAt: Instant,
    /** Missing sun events are possible; they must not discard otherwise useful weather. */
    val sunrise: ZonedDateTime?,
    val sunset: ZonedDateTime?,
    val humidity: Int,
    val windKmh: Double,
    val uvIndexMax: Double,
    val precipProbabilityMax: Int?,
    val aqi: Int?,
)

data class Place(
    val name: String,
    val region: String?,
    val country: String?,
    val latitude: Double,
    val longitude: Double,
) {
    val displayName: String
        get() = listOfNotNull(name, region, country).joinToString(", ")
}

/** A result belongs to one city even while another city's request is in flight. */
data class WeatherStatus(
    val location: Coordinates? = null,
    val data: WeatherState? = null,
    val receivedAt: Instant? = null,
    val refreshFailed: Boolean = false,
) {
    fun forLocation(selected: Coordinates?): WeatherStatus =
        if (location == selected) this else WeatherStatus(location = selected)

    fun notice(now: Instant): String? {
        if (location == null) return null
        val sample = data ?: return if (refreshFailed) "Weather unavailable" else "Loading weather…"
        val age = Duration.between(sample.observedAt, now)
        val ageText = when {
            age.isNegative -> "timestamp ahead"
            age.toMinutes() < 1 -> "just updated"
            age.toMinutes() < 60 -> "${age.toMinutes()}m old"
            else -> "${age.toHours()}h old"
        }
        return when {
            refreshFailed -> "Refresh failed · $ageText"
            age.isNegative || age >= Duration.ofHours(1) -> "Weather stale · $ageText"
            else -> null
        }
    }
}

/** Phone clock/schedule stay local. Sun comparisons use real instants in the selected city's day. */
internal fun isNight(now: Instant, weather: WeatherState?, phoneZone: ZoneId): Boolean {
    if (weather != null) {
        val cityNow = now.atZone(weather.zone)
        val sunrise = weather.sunrise
        val sunset = weather.sunset
        if (weather.forecastDate == cityNow.toLocalDate() && sunrise != null && sunset != null) {
            return now.isBefore(sunrise.toInstant()) || !now.isBefore(sunset.toInstant())
        }
    }
    // Without today's complete sun times, preserve the documented phone-local fallback.
    val hour = now.atZone(phoneZone).hour
    return hour < 7 || hour >= 19
}

internal fun inWindow(now: LocalTime, start: LocalTime, end: LocalTime): Boolean = when {
    start == end -> false
    start.isBefore(end) -> !now.isBefore(start) && now.isBefore(end)
    else -> !now.isBefore(start) || now.isBefore(end)
}
