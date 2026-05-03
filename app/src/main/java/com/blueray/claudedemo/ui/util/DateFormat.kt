package com.blueray.claudedemo.ui.util

import android.content.res.Resources
import com.blueray.claudedemo.R
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

private fun startOfDay(timeMs: Long): Long {
    val cal = Calendar.getInstance().apply {
        timeInMillis = timeMs
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}

fun formatDueDate(
    epochMs: Long,
    resources: Resources,
    now: Long = System.currentTimeMillis(),
): String {
    val today = startOfDay(now)
    val target = startOfDay(epochMs)
    val days = ((target - today) / (24L * 60 * 60 * 1000)).toInt()
    return when (days) {
        0 -> resources.getString(R.string.date_today)
        1 -> resources.getString(R.string.date_tomorrow)
        -1 -> resources.getString(R.string.date_yesterday)
        in -6..-2 -> resources.getString(R.string.date_days_ago, -days)
        in 2..6 -> resources.getString(R.string.date_in_days, days)
        else -> DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(epochMs))
    }
}
