package com.bitrix24.workday

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.application.ApplicationManager

class PauseWorkdayAction : AnAction() {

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
                    "OPENED" -> {
                        // Рабочий день идет - ставим на паузу
                        bitrixService.pauseWorkday { success, pauseError ->
                            ApplicationManager.getApplication().invokeLater {
                                if (success) {
                                    // После успешной паузы - снова запрашиваем статус и синхронизируем
                                    bitrixService.getStatus { newStatus, newError ->
                                        ApplicationManager.getApplication().invokeLater {
                                            if (newStatus != null) {
                                                timerService.syncFromBitrix24(newStatus)
                                                Messages.showInfoMessage(
                                                    "Рабочий день поставлен на паузу",
                                                    "Bitrix24 Workday"
                                                )
                                            } else {
                                                // Если не удалось получить статус - просто ставим на паузу локально
                                                timerService.pause()
                                                Messages.showInfoMessage(
                                                    "Рабочий день поставлен на паузу",
                                                    "Bitrix24 Workday"
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Messages.showErrorDialog(
                                        "Ошибка при постановке на паузу:\n$pauseError",
                                        "Bitrix24 Workday"
                                    )
                                }
                            }
                        }
                    }
                    "PAUSED" -> {
                        // Рабочий день на паузе - возобновляем
                        bitrixService.resumeWorkday { success, resumeError ->
                            ApplicationManager.getApplication().invokeLater {
                                if (success) {
                                    // После успешного возобновления - снова запрашиваем статус и синхронизируем
                                    bitrixService.getStatus { newStatus, newError ->
                                        ApplicationManager.getApplication().invokeLater {
                                            if (newStatus != null) {
                                                timerService.syncFromBitrix24(newStatus)

                                                // Вычисляем текущее время работы
                                                val workTime = TimeCalculator.calculateWorkTime(newStatus)

                                                Messages.showInfoMessage(
                                                    "Рабочий день возобновлен\nТекущая длительность дня: $workTime",
                                                    "Bitrix24 Workday"
                                                )
                                            } else {
                                                // Если не удалось получить статус - просто возобновляем локально
                                                timerService.resume()
                                                Messages.showInfoMessage(
                                                    "Рабочий день возобновлен",
                                                    "Bitrix24 Workday"
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Messages.showErrorDialog(
                                        "Ошибка при возобновлении:\n$resumeError",
                                        "Bitrix24 Workday"
                                    )
                                }
                            }
                        }
                    }
                    "CLOSED" -> {
                        Messages.showInfoMessage(
                            "Рабочий день не начат. Сначала начните рабочий день.",
                            "Bitrix24 Workday"
                        )
                    }
                }
            }
        }
    }

    override fun update(e: AnActionEvent) {
        val timerService = WorkdayTimerService.getInstance()
        val presentation = e.presentation

        // Кнопка видна только когда рабочий день запущен
        presentation.isVisible = timerService.isRunning()
        presentation.isEnabled = timerService.isRunning()

        if (timerService.isPaused()) {
            presentation.text = "Продолжить"
            presentation.description = "Возобновить учет времени"
        } else {
            presentation.text = "Пауза"
            presentation.description = "Приостановить учет времени"
        }
    }
}