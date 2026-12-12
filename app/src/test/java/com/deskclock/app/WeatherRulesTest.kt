package com.deskclock.app

import com.deskclock.app.weather.*
import com.deskclock.app.ui.frameSeconds
import java.time.*
import org.junit.Assert.*
import org.junit.Test

internal fun sampleWeather(zone: String = "Asia/Kolkata"): WeatherState {
    val tz = ZoneId.of(zone)
    return WeatherState(26.0, WeatherKind.CLEAR, tz, LocalDate.parse("2026-11-05"),
        Instant.parse("2026-11-05T14:00:00Z"),
        LocalDateTime.parse("2026-11-05T06:15:00").atZone(tz),
        LocalDateTime.parse("2026-11-05T17:50:00").atZone(tz),
        60, 8.0, 4.0, 20, 35)
}

class WeatherRulesTest {
    @Test fun citySunUsesTheSameInstantAsThePhone() {
        val now = Instant.parse("2026-11-05T14:00:00Z")
        val phone = ZoneId.of("Europe/Berlin")
        assertEquals(15, now.atZone(phone).hour)
        assertEquals(19, now.atZone(sampleWeather().zone).hour)
        assertTrue(isNight(now, sampleWeather(), phone))
        assertFalse(isNight(now, sampleWeather("Europe/Berlin"), phone))
    }

    @Test fun sunDateUsesCityDateAcrossMidnight() {
        val now = Instant.parse("2026-11-04T23:30:00Z") // Berlin Nov5, New York Nov4
        val original = sampleWeather("America/New_York")
        val weather = original.copy(forecastDate = LocalDate.parse("2026-11-04"),
            sunrise = original.sunrise!!.minusDays(1), sunset = original.sunset!!.minusDays(1))
        assertTrue(isNight(now, weather, ZoneId.of("Europe/Berlin")))
    }

    @Test fun sunBoundariesAndDaylightSavingUseZonedTimes() {
        val tz = ZoneId.of("Europe/Berlin")
        for (date in listOf(LocalDate.parse("2026-03-29"), LocalDate.parse("2026-10-25"))) {
            val rise = date.atTime(7, 0).atZone(tz)
            val set = date.atTime(18, 0).atZone(tz)
            val weather = sampleWeather().copy(zone = tz, forecastDate = date, sunrise = rise, sunset = set)
            assertTrue(isNight(rise.toInstant().minusSeconds(1), weather, ZoneId.of("UTC")))
            assertFalse(isNight(rise.toInstant(), weather, ZoneId.of("UTC")))
            assertTrue(isNight(set.toInstant(), weather, ZoneId.of("UTC")))
        }
    }

    @Test fun oldOrMissingSunTimesUsePhoneFallback() {
        val zone = ZoneId.of("Europe/Berlin")
        val now = Instant.parse("2026-11-06T14:00:00Z")
        assertFalse(isNight(now, sampleWeather(), zone))
        assertFalse(isNight(now, null, zone))
        assertFalse(isNight(Instant.parse("2026-11-05T14:00:00Z"), sampleWeather().copy(sunrise = null), zone))
        assertTrue(isNight(Instant.parse("2026-11-05T18:00:00Z"), null, zone))
    }

    @Test fun fixedScheduleStillHandlesMidnightAndEqualEndpoints() {
        val start = LocalTime.of(22, 0); val end = LocalTime.of(6, 0)
        assertTrue(inWindow(start, start, end))
        assertTrue(inWindow(LocalTime.MIDNIGHT, start, end))
        assertFalse(inWindow(end, start, end))
        assertFalse(inWindow(LocalTime.NOON, start, end))
        assertFalse(inWindow(start, start, start))
        assertTrue(inWindow(LocalTime.NOON, LocalTime.of(10, 0), LocalTime.of(13, 0)))
    }

    @Test fun wrongCityIsHiddenBeforeNewFetchCompletes() {
        val a = Coordinates(48.1, 11.5); val b = Coordinates(12.9, 77.6)
        val status = WeatherStatus(a, sampleWeather(), Instant.now())
        assertSame(status, status.forLocation(a))
        assertNull(status.forLocation(b).data)
        assertEquals("Loading weather…", status.forLocation(b).notice(Instant.now()))
        assertNull(status.forLocation(null).data)
    }

    @Test fun staleAndFailedReadingsAreExplicit() {
        val weather = sampleWeather(); val now = weather.observedAt
        val status = WeatherStatus(Coordinates(12.9, 77.6), weather, now)
        assertNull(status.notice(now.plusSeconds(59 * 60)))
        assertEquals("Weather stale · 1h old", status.notice(now.plusSeconds(60 * 60)))
        assertEquals("Refresh failed · 5m old", status.copy(refreshFailed = true).notice(now.plusSeconds(300)))
        assertEquals("Weather unavailable", status.copy(data = null, refreshFailed = true).notice(now))
        assertEquals("Weather stale · timestamp ahead", status.notice(now.minusSeconds(1)))
        // Downloading an old observation now must not make it appear fresh.
        assertEquals("Weather stale · 2h old", status.copy(receivedAt = now.plusSeconds(7200)).notice(now.plusSeconds(7200)))
    }

    @Test fun animationRetainsFrameResolutionAfterLongUptime() {
        for (days in listOf(0L, 7L, 14L, 30L, 365L)) {
            val start = days * 86_400_000_000_000L
            val times = (0 until 30).map { frameSeconds(start + it * 33_333_333L) }
            assertEquals("days=$days", 30, times.toSet().size)
            times.zipWithNext().forEach { (a, b) -> assertEquals(1.0 / 30, b - a, 0.000001) }
        }
    }
}
