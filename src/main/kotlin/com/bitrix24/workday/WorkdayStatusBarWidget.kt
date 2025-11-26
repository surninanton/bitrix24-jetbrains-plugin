package com.bitrix24.workday

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.StatusBar
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.util.Consumer

class WorkdayStatusBarWidgetFactory : StatusBarWidgetFactory {
    override fun getId() = "Bitrix24WorkdayTimer"

    override fun getDisplayName() = "Bitrix24 Workday Timer"

    override fun isAvailable(project: Project) = true

    override fun createWidget(project: Project) = WorkdayStatusBarWidget()

    override fun disposeWidget(widget: StatusBarWidget) {
        if (widget is WorkdayStatusBarWidget) {
            widget.dispose()
        }
    }

    override fun canBeEnabledOn(statusBar: StatusBar) = true
}

class WorkdayStatusBarWidget : StatusBarWidget, StatusBarWidget.TextPresentation {
    private val timerService = WorkdayTimerService.getInstance()
    private var myStatusBar: StatusBar? = null

    private val updateListener: () -> Unit = {
        myStatusBar?.updateWidget(ID())
    }

    init {
        timerService.addListener(updateListener)
    }

    override fun ID() = "Bitrix24WorkdayTimer"

    override fun install(statusBar: StatusBar) {
        myStatusBar = statusBar
    }

    override fun dispose() {
        timerService.removeListener(updateListener)
        myStatusBar = null
    }

    override fun getPresentation() = this

    override fun getText(): String {
        return when {
            !timerService.isRunning() -> "⏱ --:--:--"
            timerService.isPaused() -> "⏸ Пауза: ${timerService.getCurrentPauseTime()}"
            else -> "⏱ ${timerService.getElapsedTime()}"
        }
    }

    override fun getAlignment() = 0.5f

    override fun getTooltipText() = when {
        !timerService.isRunning() -> "Рабочий день не начат"
        timerService.isPaused() -> "Пауза (${timerService.getCurrentPauseTime()}) • Время работы: ${timerService.getElapsedTime()}"
        else -> "Время работы в Bitrix24: ${timerService.getElapsedTime()}"
    }

    override fun getClickConsumer(): Consumer<java.awt.event.MouseEvent>? {
        return Consumer { event ->
            if (!timerService.isRunning()) return@Consumer

            val bitrixService = Bitrix24Service.getInstance()

            // Запрашиваем статус из Bitrix24
            bitrixService.getStatus { status, error ->
                com.intellij.openapi.application.ApplicationManager.getApplication().invokeLater {
                    if (status != null) {
                        showStatisticsDialog(status)
                    } else {
                        com.intellij.openapi.ui.Messages.showErrorDialog(
                            "Не удалось получить статистику: ${error ?: "неизвестная ошибка"}",
                            "Bitrix24 Workday"
                        )
                    }
                }
            }
        }
    }

    private fun showStatisticsDialog(status: TimemanStatus) {
        val statistics = TimeCalculator.formatStatistics(status)

        val statusText = when (status.status) {
            "OPENED" -> "Работа идет"
            "PAUSED" -> "На паузе"
            "CLOSED" -> "День завершен"
            else -> "Неизвестно"
        }

        val message = """
            Статус: $statusText

            Время работы: ${statistics.workTime}
            Время на паузах: ${statistics.pauseTime}
            Общее время: ${statistics.totalTime}
        """.trimIndent()

        com.intellij.openapi.ui.Messages.showInfoMessage(
            message,
            "Статистика рабочего дня"
        )
    }
}