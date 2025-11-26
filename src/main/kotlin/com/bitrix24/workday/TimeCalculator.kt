package com.bitrix24.workday

import java.time.Duration
import java.time.LocalDateTime

object TimeCalculator {
    /**
     * Calculates work time from Bitrix24 status
     * Formula: (current_time - TIME_START) - TIME_LEAKS
     */
    fun calculateWorkTime(status: TimemanStatus): String {
        val startTime = status.getStartTime()
        val timeLeaksSeconds = status.getTimeLeaksSeconds()

        if (startTime == null) {
            return "00:00:00"
        }

        val now = LocalDateTime.now()
        val totalSeconds = Duration.between(startTime, now).seconds
        val workSeconds = totalSeconds - timeLeaksSeconds

        return formatTime(workSeconds.toInt())
    }

    /**
     * Formats seconds to HH:MM:SS format
     */
    fun formatTime(seconds: Int): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, secs)
    }

    /**
     * Formats time from Bitrix24 status including work time, pause time, and total time
     */
    fun formatStatistics(status: TimemanStatus): WorkdayStatistics {
        val startTime = status.getStartTime()
        val timeLeaksSeconds = status.getTimeLeaksSeconds()

        val workTime = if (startTime != null) {
            val now = LocalDateTime.now()
            val totalSeconds = Duration.between(startTime, now).seconds
            val workSeconds = totalSeconds - timeLeaksSeconds
            formatTime(workSeconds.toInt())
        } else {
            "00:00:00"
        }

        val pauseTime = formatTime(timeLeaksSeconds)

        val totalTime = if (startTime != null) {
            val now = LocalDateTime.now()
            val totalSeconds = Duration.between(startTime, now).seconds
            formatTime(totalSeconds.toInt())
        } else {
            "00:00:00"
        }

        return WorkdayStatistics(workTime, pauseTime, totalTime)
    }
}

data class WorkdayStatistics(
    val workTime: String,
    val pauseTime: String,
    val totalTime: String
)