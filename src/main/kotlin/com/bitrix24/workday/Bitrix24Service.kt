package com.bitrix24.workday

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import okhttp3.*
import com.google.gson.Gson
import java.io.IOException

data class TimemanStatus(
    val status: String, // OPENED, PAUSED, CLOSED
    val time_start: String?, // время начала рабочего дня в формате ISO 8601
    val time_finish: String?, // время окончания
    val duration: String?, // продолжительность в формате "HH:MM:SS" (заполняется только после завершения дня!)
    val time_leaks: String? // время перерывов в формате "HH:MM:SS"
) {
    // Конвертирует строку времени "HH:MM:SS" в секунды
    fun getDurationSeconds(): Int {
        return parseTimeToSeconds(duration)
    }

    fun getTimeLeaksSeconds(): Int {
        return parseTimeToSeconds(time_leaks)
    }

    // Парсит TIME_START и возвращает LocalDateTime
    fun getStartTime(): java.time.LocalDateTime? {
        if (time_start.isNullOrBlank()) return null

        try {
            // Парсим ISO 8601: "2025-11-26T09:13:20+05:00"
            val zonedDateTime = java.time.ZonedDateTime.parse(time_start)
            // Конвертируем в локальное время системы
            return zonedDateTime.toLocalDateTime()
        } catch (e: Exception) {
            return null
        }
    }

    private fun parseTimeToSeconds(timeStr: String?): Int {
        if (timeStr.isNullOrBlank()) return 0

        try {
            val parts = timeStr.split(":")
            if (parts.size != 3) return 0

            val hours = parts[0].toIntOrNull() ?: 0
            val minutes = parts[1].toIntOrNull() ?: 0
            val seconds = parts[2].toIntOrNull() ?: 0

            return hours * 3600 + minutes * 60 + seconds
        } catch (e: Exception) {
            return 0
        }
    }
}

@Service
class Bitrix24Service {
    private val client = OkHttpClient()
    private val gson = Gson()

    private var webhookUrl = ""

    fun startWorkday(callback: (Boolean, String?) -> Unit) {
        if (webhookUrl.isEmpty()) {
            callback(false, "Webhook URL не настроен. Настройте его в Settings → Tools → Bitrix24")
            return
        }

        val url = "${webhookUrl}/timeman.open"

        val request = Request.Builder()
            .url(url)
            .post(FormBody.Builder().build())
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(false, "Ошибка подключения: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (it.isSuccessful) {
                        val body = it.body?.string()
                        try {
                            val jsonResponse = gson.fromJson(body, Map::class.java)
                            if (jsonResponse.containsKey("error")) {
                                callback(false, "Ошибка Bitrix24: ${jsonResponse["error_description"]}")
                            } else {
                                callback(true, null)
                            }
                        } catch (e: Exception) {
                            callback(false, "Ошибка парсинга ответа: ${e.message}")
                        }
                    } else {
                        callback(false, "HTTP ошибка: ${it.code}")
                    }
                }
            }
        })
    }

    fun stopWorkday(callback: (Boolean, String?) -> Unit) {
        if (webhookUrl.isEmpty()) {
            callback(false, "Webhook URL не настроен")
            return
        }

        val url = "${webhookUrl}/timeman.close"

        val request = Request.Builder()
            .url(url)
            .post(FormBody.Builder().build())
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(false, "Ошибка подключения: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (it.isSuccessful) {
                        val body = it.body?.string()
                        try {
                            val jsonResponse = gson.fromJson(body, Map::class.java)
                            if (jsonResponse.containsKey("error")) {
                                callback(false, "Ошибка Bitrix24: ${jsonResponse["error_description"]}")
                            } else {
                                callback(true, null)
                            }
                        } catch (e: Exception) {
                            callback(false, "Ошибка парсинга ответа: ${e.message}")
                        }
                    } else {
                        callback(false, "HTTP ошибка: ${it.code}")
                    }
                }
            }
        })
    }

    fun getStatus(callback: (TimemanStatus?, String?) -> Unit) {
        if (webhookUrl.isEmpty()) {
            callback(null, "Webhook URL не настроен")
            return
        }

        val url = "${webhookUrl}/timeman.status"

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(null, "Ошибка подключения: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (it.isSuccessful) {
                        val body = it.body?.string()
                        try {
                            val jsonResponse = gson.fromJson(body, Map::class.java) as? Map<*, *>
                            if (jsonResponse?.containsKey("error") == true) {
                                callback(null, "Ошибка Bitrix24: ${jsonResponse["error_description"]}")
                            } else {
                                val result = jsonResponse?.get("result") as? Map<*, *>
                                val status = TimemanStatus(
                                    status = result?.get("STATUS") as? String ?: "CLOSED",
                                    time_start = result?.get("TIME_START") as? String,
                                    time_finish = result?.get("TIME_FINISH") as? String,
                                    duration = result?.get("DURATION") as? String,
                                    time_leaks = result?.get("TIME_LEAKS") as? String
                                )
                                callback(status, null)
                            }
                        } catch (e: Exception) {
                            callback(null, "Ошибка парсинга ответа: ${e.message}")
                        }
                    } else {
                        callback(null, "HTTP ошибка: ${it.code}")
                    }
                }
            }
        })
    }

    fun pauseWorkday(callback: (Boolean, String?) -> Unit) {
        if (webhookUrl.isEmpty()) {
            callback(false, "Webhook URL не настроен")
            return
        }

        val url = "${webhookUrl}/timeman.pause"

        val request = Request.Builder()
            .url(url)
            .post(FormBody.Builder().build())
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(false, "Ошибка подключения: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (it.isSuccessful) {
                        val body = it.body?.string()
                        try {
                            val jsonResponse = gson.fromJson(body, Map::class.java)
                            if (jsonResponse.containsKey("error")) {
                                callback(false, "Ошибка Bitrix24: ${jsonResponse["error_description"]}")
                            } else {
                                callback(true, null)
                            }
                        } catch (e: Exception) {
                            callback(false, "Ошибка парсинга ответа: ${e.message}")
                        }
                    } else {
                        callback(false, "HTTP ошибка: ${it.code}")
                    }
                }
            }
        })
    }

    fun resumeWorkday(callback: (Boolean, String?) -> Unit) {
        // Для возобновления используется timeman.open
        if (webhookUrl.isEmpty()) {
            callback(false, "Webhook URL не настроен")
            return
        }

        val url = "${webhookUrl}/timeman.open"

        val request = Request.Builder()
            .url(url)
            .post(FormBody.Builder().build())
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(false, "Ошибка подключения: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (it.isSuccessful) {
                        val body = it.body?.string()
                        try {
                            val jsonResponse = gson.fromJson(body, Map::class.java)
                            if (jsonResponse.containsKey("error")) {
                                callback(false, "Ошибка Bitrix24: ${jsonResponse["error_description"]}")
                            } else {
                                callback(true, null)
                            }
                        } catch (e: Exception) {
                            callback(false, "Ошибка парсинга ответа: ${e.message}")
                        }
                    } else {
                        callback(false, "HTTP ошибка: ${it.code}")
                    }
                }
            }
        })
    }

    fun setWebhookUrl(url: String) {
        webhookUrl = url.trimEnd('/')
    }

    fun getWebhookUrl(): String = webhookUrl

    companion object {
        fun getInstance(): Bitrix24Service = service()
    }
}