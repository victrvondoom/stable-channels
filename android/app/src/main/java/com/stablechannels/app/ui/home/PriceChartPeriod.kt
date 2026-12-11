package com.stablechannels.app.ui.home

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Time periods available for price chart display. */
enum class ChartPeriod(val label: String, val days: Int, val usesHourly: Boolean) {
    DAY_1("1D", 1, true),
    WEEK_1("1W", 7, true),
    MONTH_1("1M", 30, true),
    MONTH_3("3M", 90, false),
    MONTH_6("6M", 180, false),
    YTD("YTD", -1, false), // computed dynamically
    YEAR_1("1Y", 365, false),
    YEAR_2("2Y", 730, false),
    YEAR_5("5Y", 1825, false),
    YEAR_10("10Y", 3650, false),
    ALL("ALL", 99999, false);

    fun effectiveDays(): Int =
        if (this == YTD) Instant.now().atZone(ZoneId.systemDefault()).dayOfYear else days

    /** YTD starts at the local calendar boundary; other periods are elapsed time. */
    fun cutoff(now: Instant = Instant.now(), zone: ZoneId = ZoneId.systemDefault()): Instant =
        if (this == YTD) {
            now.atZone(zone).toLocalDate().withDayOfYear(1).atStartOfDay(zone).toInstant()
        } else {
            now.minus(days.toLong(), ChronoUnit.DAYS)
        }
}
