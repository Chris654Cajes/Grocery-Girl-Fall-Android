// File: util/DateRange.kt
package com.grocerygirlfall.app.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/** A concrete, inclusive [startMs, endMs] millisecond window plus a human label. */
data class ResolvedRange(
    val startMs: Long,
    val endMs: Long,
    val label: String
)

enum class RangePreset {
    DAILY, WEEKLY, MONTHLY, YEARLY, CUSTOM
}

object DateRangeResolver {

    private val zone = ZoneId.systemDefault()

    fun resolve(
        preset: RangePreset,
        customStart: LocalDate? = null,
        customEnd: LocalDate? = null
    ): ResolvedRange {
        val today = LocalDate.now(zone)
        return when (preset) {
            RangePreset.DAILY -> dayRange(today, "Today · ${format(today)}")
            RangePreset.WEEKLY -> {
                val start = today.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                val end = start.plusDays(6)
                spanRange(start, end, "This Week · ${format(start)} – ${format(end)}")
            }
            RangePreset.MONTHLY -> {
                val start = today.with(TemporalAdjusters.firstDayOfMonth())
                val end = today.with(TemporalAdjusters.lastDayOfMonth())
                spanRange(start, end, "This Month · ${monthYear(today)}")
            }
            RangePreset.YEARLY -> {
                val start = today.with(TemporalAdjusters.firstDayOfYear())
                val end = today.with(TemporalAdjusters.lastDayOfYear())
                spanRange(start, end, "This Year · ${today.year}")
            }
            RangePreset.CUSTOM -> {
                val start = customStart ?: today
                val end = customEnd ?: start
                spanRange(start, end, "${format(start)} – ${format(end)}")
            }
        }
    }

    private fun dayRange(day: LocalDate, label: String): ResolvedRange {
        val start = day.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = day.atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()
        return ResolvedRange(start, end, label)
    }

    private fun spanRange(start: LocalDate, end: LocalDate, label: String): ResolvedRange {
        val startMs = start.atStartOfDay(zone).toInstant().toEpochMilli()
        val endMs = end.atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()
        return ResolvedRange(startMs, endMs, label)
    }

    private fun format(date: LocalDate): String {
        val month = date.month.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault())
        return "$month ${date.dayOfMonth}, ${date.year}"
    }

    private fun monthYear(date: LocalDate): String {
        val month = date.month.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.getDefault())
        return "$month ${date.year}"
    }
}
