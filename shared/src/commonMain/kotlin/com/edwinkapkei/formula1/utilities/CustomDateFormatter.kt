package com.edwinkapkei.formula1.utilities

import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

object CustomDateFormatter {
    private val monthAbbreviations =
        listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")

    fun getCurrentYear(): String {
        return currentUtcDate().year.toString()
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
            LocalDate.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    fun formatDay(date: LocalDate): String {
        return date.day.toString().padStart(2, '0')
    }

    fun formatMonth(date: LocalDate): String {
        @Suppress("DEPRECATION") val monthNumber = date.monthNumber
        return monthAbbreviations[monthNumber - 1]
    }

    fun formatLocalTime(timeString: String): String {
        return try {
            // F1 API times are usually "HH:mm:ssZ"
            val time = LocalTime.parse(timeString.removeSuffix("Z"))

            // Combine with today's UTC date, then convert to system default zone
            val utcInstant = LocalDateTime(currentUtcDate(), time).toInstant(TimeZone.UTC)
            val localDateTime = utcInstant.toLocalDateTime(TimeZone.currentSystemDefault())

            "${localDateTime.hour.toString().padStart(2, '0')}:" +
                localDateTime.minute.toString().padStart(2, '0')
        } catch (e: Exception) {
            timeString.take(5)
        }
    }

    fun daysBetween(a: LocalDate, b: LocalDate): Long {
        return a.daysUntil(b).toLong()
    }

    fun isRaceCompleted(dateString: String, timeString: String?): Boolean {
        return try {
            val date = LocalDate.parse(dateString)
            val now = Clock.System.now()

            if (timeString != null) {
                val time = LocalTime.parse(timeString.removeSuffix("Z"))
                val raceInstant = LocalDateTime(date, time).toInstant(TimeZone.UTC)
                // Assuming race takes about 2 hours
                now > raceInstant.plus(2.hours)
            } else {
                currentUtcDate() > date
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun currentUtcDate(): LocalDate {
        return Clock.System.now().toLocalDateTime(TimeZone.UTC).date
    }
}
