package com.bitrix24.workday

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.application.ApplicationManager

class StartWorkdayAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val timerService = WorkdayTimerService.getInstance()
        val bitrixService = Bitrix24Service.getInstance()

        // Сначала проверяем статус в Bitrix24
        bitrixService.getStatus { status, error ->
            ApplicationManager.getApplication().invokeLater {
                if (error != null) {
                    Messages.showErrorDialog(
                        "Ошибка при получении статуса:\n$error",
                        "Bitrix24 Workday"
                    )
                    return@invokeLater
                }

                if (status == null) {
                    Messages.showErrorDialog(
                        "Не удалось получить статус рабочего дня",
                        "Bitrix24 Workday"
                    )
                    return@invokeLater
                }

                // Синхронизируем локальный таймер с Bitrix24
                timerService.syncFromBitrix24(status)

                when (status.status) {
                    "OPENED", "PAUSED" -> {
                        // Рабочий день уже идет - вычисляем время работы
                        val timeStr = TimeCalculator.calculateWorkTime(status)
                        val statusText = if (status.status == "PAUSED") "на паузе" else "идет"

                        Messages.showInfoMessage(
                            "Рабочий день уже начат в Bitrix24 и $statusText\nВремя работы: $timeStr",
                            "Bitrix24 Workday"
                        )
                    }
                    "CLOSED" -> {
                        // Рабочий день не начат - начинаем его
                        bitrixService.startWorkday { success, startError ->
                            ApplicationManager.getApplication().invokeLater {
                                if (success) {
                                    // После успешного старта - запрашиваем статус и синхронизируем
                                    bitrixService.getStatus { newStatus, newError ->
                                        ApplicationManager.getApplication().invokeLater {
                                            if (newStatus != null) {
                                                timerService.syncFromBitrix24(newStatus)
                                                Messages.showInfoMessage(
                                                    "Рабочий день начат! Таймер запущен.",
                                                    "Bitrix24 Workday"
                                                )
                                            } else {
                                                // Если не удалось получить статус - просто запускаем локально
                                                timerService.start()
                                                Messages.showInfoMessage(
                                                    "Рабочий день начат! Таймер запущен.",
                                                    "Bitrix24 Workday"
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Messages.showErrorDialog(
                                        "Ошибка при начале рабочего дня:\n$startError",
                                        "Bitrix24 Workday"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun update(e: AnActionEvent) {
        val timerService = WorkdayTimerService.getInstance()
        val presentation = e.presentation

        // Кнопка видна всегда
        presentation.isVisible = true
        // Кнопка активна только когда рабочий день НЕ запущен
        presentation.isEnabled = !timerService.isRunning()

        presentation.text = "Начать рабочий день"
        presentation.description = "Запустить учет времени в Bitrix24"
    }
}