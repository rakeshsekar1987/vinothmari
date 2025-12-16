package com.expensewise.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object DateUtils {
    
    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
    private val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")
    private val shortMonthYearFormatter = DateTimeFormatter.ofPattern("MMM yyyy")
    
    fun formatDate(date: LocalDate): String {
        return date.format(dateFormatter)
    }
    
    fun formatDateTime(dateTime: LocalDateTime): String {
        return dateTime.format(dateTimeFormatter)
    }
    
    fun formatTime(dateTime: LocalDateTime): String {
        return dateTime.format(timeFormatter)
    }
    
    fun formatMonthYear(yearMonth: YearMonth): String {
        return yearMonth.format(monthYearFormatter)
    }
    
    fun formatShortMonthYear(yearMonth: YearMonth): String {
        return yearMonth.format(shortMonthYearFormatter)
    }
    
    fun getRelativeDate(dateTime: LocalDateTime): String {
        val now = LocalDateTime.now()
        val today = now.toLocalDate()
        val date = dateTime.toLocalDate()
        
        return when {
            date == today -> "Today"
            date == today.minusDays(1) -> "Yesterday"
            ChronoUnit.DAYS.between(date, today) < 7 -> date.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
            else -> formatDate(date)
        }
    }
    
    fun getStartOfMonth(yearMonth: YearMonth): LocalDateTime {
        return yearMonth.atDay(1).atStartOfDay()
    }
    
    fun getEndOfMonth(yearMonth: YearMonth): LocalDateTime {
        return yearMonth.atEndOfMonth().atTime(23, 59, 59)
    }
    
    fun getDaysInMonth(yearMonth: YearMonth): Int {
        return yearMonth.lengthOfMonth()
    }
    
    fun getCurrentYearMonth(): YearMonth {
        return YearMonth.now()
    }
    
    fun getPreviousYearMonth(yearMonth: YearMonth): YearMonth {
        return yearMonth.minusMonths(1)
    }
    
    fun getNextYearMonth(yearMonth: YearMonth): YearMonth {
        return yearMonth.plusMonths(1)
    }
}
