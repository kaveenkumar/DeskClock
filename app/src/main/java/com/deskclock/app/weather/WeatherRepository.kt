package com.deskclock.app.weather

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.ZoneId

/**
 * Open-Meteo: keyless and free for non-commercial use, which keeps the app free of secrets and
 * accounts. Weather, air quality, and geocoding are separate endpoints of the same service.
 */
class WeatherRepository {

    suspend fun fetch(latitude: Double, longitude: Double): WeatherState = withContext(Dispatchers.IO) {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$latitude&longitude=$longitude" +
            "&current=temperature_2m,weather_code,relative_humidity_2m,wind_speed_10m" +
            "&daily=sunrise,sunset,uv_index_max,precipitation_probability_max" +
            "&forecast_days=1&timezone=auto"
        coroutineContext.ensureActive()
        val json = JSONObject(httpGet(url))
        coroutineContext.ensureActive()
        val zone = ZoneId.of(json.getString("timezone"))
        val current = json.getJSONObject("current")
        val daily = json.getJSONObject("daily")

        // Air quality is a different host; its failure must not take the weather down with it.
        val aqi = try {
            val aqiUrl = "https://air-quality-api.open-meteo.com/v1/air-quality" +
                "?latitude=$latitude&longitude=$longitude&current=european_aqi"
            JSONObject(httpGet(aqiUrl)).getJSONObject("current").getInt("european_aqi")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
        coroutineContext.ensureActive()

        WeatherState(
            temperatureC = current.getDouble("temperature_2m"),
            kind = kindOf(current.getInt("weather_code")),
            zone = zone,
            forecastDate = LocalDate.parse(daily.getJSONArray("time").getString(0)),
            observedAt = LocalDateTime.parse(current.getString("time")).atZone(zone).toInstant(),
            sunrise = daily.optJSONArray("sunrise")?.takeIf { !it.isNull(0) }
                ?.getString(0)?.let { LocalDateTime.parse(it).atZone(zone) },
            sunset = daily.optJSONArray("sunset")?.takeIf { !it.isNull(0) }
                ?.getString(0)?.let { LocalDateTime.parse(it).atZone(zone) },
            humidity = current.optInt("relative_humidity_2m", 0),
            windKmh = current.optDouble("wind_speed_10m", 0.0),
            uvIndexMax = daily.optJSONArray("uv_index_max")?.optDouble(0, 0.0) ?: 0.0,
            precipProbabilityMax = daily.optJSONArray("precipitation_probability_max")
                ?.takeIf { !it.isNull(0) }?.optInt(0),
            aqi = aqi,
        )
    }

    suspend fun geocode(query: String): List<Place> = withContext(Dispatchers.IO) {
        val url = "https://geocoding-api.open-meteo.com/v1/search" +
            "?name=${URLEncoder.encode(query, "UTF-8")}&count=6&language=en&format=json"
        coroutineContext.ensureActive()
        val json = JSONObject(httpGet(url))
        coroutineContext.ensureActive()
        val results = json.optJSONArray("results") ?: return@withContext emptyList()
        (0 until results.length()).map { i ->
            val place = results.getJSONObject(i)
            Place(
                name = place.getString("name"),
                region = place.optString("admin1").takeIf { it.isNotBlank() },
                country = place.optString("country").takeIf { it.isNotBlank() },
                latitude = place.getDouble("latitude"),
                longitude = place.getDouble("longitude"),
            )
        }
    }

    private fun httpGet(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.inputStream.bufferedReader().readText()
        } finally {
            connection.disconnect()
        }
    }

    private fun kindOf(wmoCode: Int): WeatherKind = when (wmoCode) {
        0 -> WeatherKind.CLEAR
        1, 2 -> WeatherKind.PARTLY
        3 -> WeatherKind.CLOUDY
        45, 48 -> WeatherKind.FOG
        in 51..67, in 80..82 -> WeatherKind.RAIN
        in 71..77, 85, 86 -> WeatherKind.SNOW
        95, 96, 99 -> WeatherKind.THUNDER
        else -> WeatherKind.CLOUDY
    }
}
