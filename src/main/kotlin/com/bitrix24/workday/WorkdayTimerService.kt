package com.bitrix24.workday

import com.intellij.openapi.Disposable
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@Service
class WorkdayTimerService : Disposable {
    private var startTime: LocalDateTime? = null
    private var pausedTime: LocalDateTime? = null
    private var totalPausedDuration: Duration = Duration.ZERO
    private var isRunning = false
    private var isPaused = false
    private val listeners = mutableListOf<() -> Unit>()
    private val executor = Executors.newSingleThreadScheduledExecutor()

    init {
        // Обновление каждую секунду (работает и во время паузы для отсчета времени паузы)
        executor.scheduleAtFixedRate({
            if (isRunning) {
                notifyListeners()
            }
        }, 0, 1, TimeUnit.SECONDS)
    }

    fun start() {
        startTime = LocalDateTime.now()
        pausedTime = null
        totalPausedDuration = Duration.ZERO
        isRunning = true
        isPaused = false
        notifyListeners()
    }

    fun syncFromBitrix24(status: TimemanStatus) {
        when (status.status) {
            "OPENED" -> {
                // Рабочий день идет - синхронизируем используя TIME_START
                isRunning = true
                isPaused = false

                // Берем время старта из Bitrix24
                val bitrixStartTime = status.getStartTime()
                if (bitrixStartTime != null) {
                    startTime = bitrixStartTime
                    totalPausedDuration = Duration.ofSeconds(status.getTimeLeaksSeconds().toLong())
                    pausedTime = null
                } else {
                    // Если не удалось распарсить TIME_START, используем текущее время
                    startTime = LocalDateTime.now()
                    totalPausedDuration = Duration.ZERO
                }
                notifyListeners()
            }
            "PAUSED" -> {
                // Рабочий день на паузе - синхронизируем используя TIME_START и TIME_LEAKS
                isRunning = true
                isPaused = true

                val bitrixStartTime = status.getStartTime()
                if (bitrixStartTime != null) {
                    startTime = bitrixStartTime

                    // TIME_LEAKS содержит ОБЩЕЕ время всех пауз
                    // Нужно вычислить время начала текущей паузы:
                    // pausedTime = текущее_время - TIME_LEAKS
                    val leaksSeconds = status.getTimeLeaksSeconds()
                    pausedTime = LocalDateTime.now().minusSeconds(leaksSeconds.toLong())

                    // totalPausedDuration содержит паузы ДО текущей паузы
                    // Это будет вычислено как TIME_LEAKS минус текущая пауза
                    totalPausedDuration = Duration.ZERO
                } else {
                    startTime = LocalDateTime.now()
                    totalPausedDuration = Duration.ZERO
                    pausedTime = LocalDateTime.now()
                }
                notifyListeners()
            }
            "CLOSED" -> {
                // Рабочий день не начат или завершен
                if (isRunning) {
                    stop()
                }
            }
        }
    }

    fun pause() {
        if (isRunning && !isPaused) {
            isPaused = true
            pausedTime = LocalDateTime.now()
            notifyListeners()
        }
    }

    fun resume() {
        if (isRunning && isPaused) {
            val pauseTime = pausedTime
            if (pauseTime != null) {
                totalPausedDuration = totalPausedDuration.plus(Duration.between(pauseTime, LocalDateTime.now()))
            }
            isPaused = false
            pausedTime = null
            notifyListeners()
        }
    }

    fun stop() {
        isRunning = false
        isPaused = false
        startTime = null
        pausedTime = null
        totalPausedDuration = Duration.ZERO
        notifyListeners()
    }

    fun getElapsedTime(): String {
        val start = startTime ?: return "00:00:00"

        val now = if (isPaused && pausedTime != null) pausedTime!! else LocalDateTime.now()
        val totalDuration = Duration.between(start, now).minus(totalPausedDuration)

        val hours = totalDuration.toHours()
        val minutes = totalDuration.toMinutes() % 60
        val seconds = totalDuration.seconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun getCurrentPauseTime(): String {
        if (!isPaused || pausedTime == null) return "00:00:00"

        val pauseDuration = Duration.between(pausedTime, LocalDateTime.now())
        val hours = pauseDuration.toHours()
        val minutes = pauseDuration.toMinutes() % 60
        val seconds = pauseDuration.seconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun isRunning() = isRunning

    fun isPaused() = isPaused

    fun addListener(listener: () -> Unit) {
        listeners.add(listener)
    }

    fun removeListener(listener: () -> Unit) {
        listeners.remove(listener)
    }

    private fun notifyListeners() {
        listeners.forEach { it() }
    }

    override fun dispose() {
        executor.shutdown()
        listeners.clear()
    }

    companion object {
        fun getInstance(): WorkdayTimerService = service()
    }
}