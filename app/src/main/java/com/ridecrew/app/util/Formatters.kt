package com.ridecrew.app.util

import java.text.DateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/** Plain-English formatting shared by every screen. All times use the phone's time zone. */
object Formatters {
    private val zone get() = ZoneId.systemDefault()
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    private val dayTimeFmt = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.getDefault())
    private val dayFmt = DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault())
    private val shortDayTimeFmt = DateTimeFormatter.ofPattern("EEE HH:mm", Locale.getDefault())

    fun time(millis: Long): String = timeFmt.format(Instant.ofEpochMilli(millis).atZone(zone))
    fun dayTime(millis: Long): String = dayTimeFmt.format(Instant.ofEpochMilli(millis).atZone(zone))
    fun day(millis: Long): String = dayFmt.format(Instant.ofEpochMilli(millis).atZone(zone))

    /** "SAT 07:30" for the next-ride label. */
    fun shortDayTime(millis: Long): String = shortDayTimeFmt.format(Instant.ofEpochMilli(millis).atZone(zone)).uppercase(Locale.getDefault())

    fun km(meters: Double): String {
        val km = meters / 1000.0
        return if (km >= 100) "${km.roundToInt()} km" else String.format(Locale.US, "%.1f km", km)
    }

    fun kmValue(km: Double): String = if (km >= 100) "${km.roundToInt()}" else String.format(Locale.US, "%.1f", km)

    fun duration(seconds: Long): String {
        val totalMin = (seconds / 60.0).roundToInt()
        val h = totalMin / 60
        val m = totalMin % 60
        return when {
            h == 0 -> "$m min"
            m == 0 -> "$h h"
            else -> "$h h $m min"
        }
    }

    fun duration(seconds: Double): String = duration(seconds.toLong())

    fun clock(millis: Long): String = time(millis)

    fun messageTime(millis: Long): String = DateFormat.getTimeInstance(DateFormat.SHORT).format(java.util.Date(millis))
}
