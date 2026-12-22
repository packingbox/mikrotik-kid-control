package com.example.kidcontrol.data.remote

import com.example.kidcontrol.data.remote.dto.SystemClockDto
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.util.Locale

object RouterClockParser {

    private val isoDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH)
    private val legacyDateFormatter = DateTimeFormatterBuilder()
        .parseCaseInsensitive()
        .appendPattern("MMM/dd/yyyy")
        .toFormatter(Locale.ENGLISH)
    private val shortMonthDayFormatter = DateTimeFormatterBuilder()
        .parseCaseInsensitive()
        .appendPattern("MMM/dd")
        .toFormatter(Locale.ENGLISH)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ENGLISH)

    fun parseRemainingSeconds(clock: SystemClockDto, nextRunRaw: String): Long? {
        val now = parseClock(clock) ?: return null
        val target = parseNextRun(nextRunRaw, now) ?: return null
        val seconds = Duration.between(now, target).seconds
        return seconds.coerceAtLeast(0L)
    }

    private fun parseClock(clock: SystemClockDto): LocalDateTime? {
        val date = parseDate(clock.date.trim()) ?: return null
        val time = runCatching { LocalTime.parse(clock.time.trim(), timeFormatter) }.getOrNull()
            ?: return null
        return LocalDateTime.of(date, time)
    }

    private fun parseDate(raw: String): LocalDate? {
        if (raw.isBlank()) return null
        return runCatching { LocalDate.parse(raw, isoDateFormatter) }.getOrNull()
            ?: runCatching { LocalDate.parse(raw, legacyDateFormatter) }.getOrNull()
    }

    private fun parseNextRun(raw: String, referenceNow: LocalDateTime): LocalDateTime? {
        val text = raw.trim()
        if (text.isBlank()) return null

        // Case 1: Only time, e.g. "14:30:00"
        runCatching { LocalTime.parse(text, timeFormatter) }.getOrNull()?.let { t ->
            val candidate = LocalDateTime.of(referenceNow.toLocalDate(), t)
            return if (candidate.isBefore(referenceNow)) candidate.plusDays(1) else candidate
        }

        val parts = text.split(" ").filter { it.isNotBlank() }
        if (parts.size == 2) {
            val time = runCatching { LocalTime.parse(parts[1], timeFormatter) }.getOrNull()
                ?: return null
            // Case 2: "2026-12-23 14:30:00" or "dec/23/2026 14:30:00"
            parseDate(parts[0])?.let { return LocalDateTime.of(it, time) }

            // Case 3: "dec/23 14:30:00" (RouterOS sometimes omits year)
            runCatching {
                val monthDay = shortMonthDayFormatter.parse(parts[0])
                val month = monthDay.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)
                val day = monthDay.get(java.time.temporal.ChronoField.DAY_OF_MONTH)
                val candidate = LocalDateTime.of(
                    LocalDate.of(referenceNow.year, month, day),
                    time
                )
                if (candidate.isBefore(referenceNow.minusDays(1))) candidate.plusYears(1) else candidate
            }.getOrNull()?.let { return it }
        }

        return null
    }
}
