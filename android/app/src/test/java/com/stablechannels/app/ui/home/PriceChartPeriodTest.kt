package com.stablechannels.app.ui.home

import com.stablechannels.app.models.PriceRecord
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class PriceChartPeriodTest {
    @Test
    fun ytdStartsAtLocalMidnightOnNewYearsDay() {
        val now = Instant.parse("2027-01-01T12:00:00Z")
        val cases =
            mapOf(
                "UTC" to "2027-01-01T00:00:00Z",
                "America/Los_Angeles" to "2027-01-01T08:00:00Z",
                "Asia/Kolkata" to "2026-12-31T18:30:00Z",
            )
        for ((zone, cutoff) in cases) {
            assertEquals(
                zone,
                Instant.parse(cutoff),
                ChartPeriod.YTD.cutoff(now, ZoneId.of(zone)),
            )
        }
    }

    @Test
    fun ytdHourlyFallbackExcludesThePreviousYear() {
        val now = Instant.parse("2027-01-01T12:00:00Z")
        fun record(at: String, source: String): PriceRecord {
            val seconds = Instant.parse(at).epochSecond
            return PriceRecord(seconds, 100.0, source, seconds)
        }
        val oldDaily = record("2026-12-31T00:00:00Z", "daily")
        val newDaily = record("2027-01-01T00:00:00Z", "daily")
        val oldHourly = record("2026-12-31T20:00:00Z", "hourly")
        val first = record("2027-01-01T00:00:00Z", "hourly")
        val second = record("2027-01-01T11:00:00Z", "hourly")
        val cutoff = ChartPeriod.YTD.cutoff(now, ZoneId.of("UTC")).epochSecond

        assertEquals(
            listOf(first, second),
            PriceChartAlgorithms.sliceHistory(
                ChartPeriod.YTD,
                listOf(oldHourly, first, second),
                listOf(oldDaily, newDaily),
                cutoff,
            ),
        )
    }

    @Test
    fun ytdUsesTheLocalYearEvenBeforeUtcNewYear() {
        val now = Instant.parse("2026-12-31T23:00:00Z")
        assertEquals(
            Instant.parse("2026-12-31T18:30:00Z"),
            ChartPeriod.YTD.cutoff(now, ZoneId.of("Asia/Kolkata")),
        )
    }

    @Test
    fun oneDayIsTwentyFourElapsedHoursAcrossDaylightSaving() {
        val now = Instant.parse("2027-03-15T06:30:00Z")
        assertEquals(
            Instant.parse("2027-03-14T06:30:00Z"),
            ChartPeriod.DAY_1.cutoff(now, ZoneId.of("America/Los_Angeles")),
        )
    }
}
