package com.dayform.app.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object DayFormClock {
    val ASIA_KOLKATA: ZoneId = ZoneId.of("Asia/Kolkata")
    val JOURNEY_START_2027: LocalDate = LocalDate.of(2027, 1, 1)
    val YEAR_IN_REVIEW_2027: LocalDate = LocalDate.of(2027, 12, 31)

    private val isoDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun nowKolkata(): ZonedDateTime = ZonedDateTime.now(ASIA_KOLKATA)

    fun effectiveToday(
        customDayStartHour: Int = 0,
        now: ZonedDateTime = nowKolkata()
    ): LocalDate {
        val local = now.toLocalDateTime()
        return if (customDayStartHour in 1..6 && local.hour < customDayStartHour) {
            local.toLocalDate().minusDays(1)
        } else {
            local.toLocalDate()
        }
    }

    fun journeyDayNumber(date: LocalDate): Int? {
        if (date.isBefore(JOURNEY_START_2027) || date.year > 2027) return null
        return ChronoUnit.DAYS.between(JOURNEY_START_2027, date).toInt() + 1
    }

    fun daysUntil2027(fromDate: LocalDate): Long {
        if (!fromDate.isBefore(JOURNEY_START_2027)) return 0L
        return ChronoUnit.DAYS.between(fromDate, JOURNEY_START_2027)
    }

    fun isBefore2027(date: LocalDate): Boolean = date.isBefore(JOURNEY_START_2027)

    fun isYearInReviewReady(today: LocalDate): Boolean = !today.isBefore(YEAR_IN_REVIEW_2027)

    fun formatIso(date: LocalDate): String = date.format(isoDateFormatter)

    fun parseIso(value: String): LocalDate = LocalDate.parse(value, isoDateFormatter)

    fun greetingForHour(hour: Int): String = when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..21 -> "Good Evening"
        else -> "Quiet Night"
    }

    fun formatTime(hhMm: String, use24Hour: Boolean): String {
        val parts = hhMm.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: return hhMm
        val m = parts.getOrNull(1)?.toIntOrNull() ?: return hhMm
        return if (use24Hour) {
            String.format("%02d:%02d", h, m)
        } else {
            val period = if (h >= 12) "PM" else "AM"
            val hour12 = when {
                h == 0 -> 12
                h > 12 -> h - 12
                else -> h
            }
            String.format("%d:%02d %s", hour12, m, period)
        }
    }
}
