package com.ldrconnect.app.utils

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.*

object DateTimeUtils {
    
    private val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.getDefault())
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm", Locale.getDefault())
    
    fun formatDate(timestamp: Long): String {
        val instant = Instant.ofEpochMilli(timestamp)
        val zonedDateTime = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault())
        return zonedDateTime.format(dateFormatter)
    }
    
    fun formatTime(timestamp: Long): String {
        val instant = Instant.ofEpochMilli(timestamp)
        val zonedDateTime = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault())
        return zonedDateTime.format(timeFormatter)
    }
    
    fun formatDateTime(timestamp: Long): String {
        val instant = Instant.ofEpochMilli(timestamp)
        val zonedDateTime = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault())
        return zonedDateTime.format(dateTimeFormatter)
    }
    
    fun convertTimezone(timestamp: Long, fromZone: String, toZone: String): String {
        val instant = Instant.ofEpochMilli(timestamp)
        val fromZonedDateTime = ZonedDateTime.ofInstant(instant, ZoneId.of(fromZone))
        val toZonedDateTime = fromZonedDateTime.withZoneSameInstant(ZoneId.of(toZone))
        return toZonedDateTime.format(dateTimeFormatter)
    }
    
    fun getTodayDateString(): String {
        return ZonedDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    }
    
    fun getSystemTimezone(): String {
        return ZoneId.systemDefault().id
    }
}
