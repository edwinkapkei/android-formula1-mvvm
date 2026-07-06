package com.edwinkapkei.formula1.utilities

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object CustomDateFormatter {
    fun getCurrentYear(): String {
        return DateTimeFormatter
            .ofPattern("yyyy")
            .withZone(ZoneOffset.UTC)
            .format(Instant.now())
    }

    fun getPreviousYear(): String {
        val year = getCurrentYear()
        val yearInt = year.toIntOrNull()
        return if (yearInt != null) {
            (yearInt - 1).toString()
        } else {
            year
        }
    }

    fun parseDate(dateString: String): LocalDate? {
        return try {
            LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (e: Exception) {
            null
        }
    }

    fun formatDay(date: LocalDate): String {
        return date.format(DateTimeFormatter.ofPattern("dd", Locale.getDefault()))
    }

    fun formatMonth(date: LocalDate): String {
        return date.format(DateTimeFormatter.ofPattern("MMM", Locale.getDefault())).uppercase()
    }

    fun formatLocalTime(timeString: String): String {
        return try {
            // F1 API times are usually "HH:mm:ssZ"
            val formatter = DateTimeFormatter.ofPattern("HH:mm:ss'Z'")
            val time = LocalTime.parse(timeString, formatter)

            // Convert UTC to system default zone
            val utcDateTime = time.atDate(LocalDate.now()).atZone(ZoneOffset.UTC)
            val localDateTime = utcDateTime.withZoneSameInstant(ZoneId.systemDefault())

            localDateTime.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
        } catch (e: Exception) {
            timeString.take(5)
        }
    }

    fun daysBetween(a: LocalDate, b: LocalDate): Long {
        return ChronoUnit.DAYS.between(a, b)
    }

    fun isRaceCompleted(dateString: String, timeString: String?): Boolean {
        return try {
            val date = LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE)
            val now = LocalDateTime.now(ZoneOffset.UTC)

            if (timeString != null) {
                val time = LocalTime.parse(timeString, DateTimeFormatter.ofPattern("HH:mm:ss'Z'"))
                val raceDateTime = LocalDateTime.of(date, time)
                // Assuming race takes about 2 hours
                now.isAfter(raceDateTime.plusHours(2))
            } else {
                LocalDate.now(ZoneOffset.UTC).isAfter(date)
            }
        } catch (e: Exception) {
            false
        }
    }
}
