package ru.mobile.network.config

/**
 * Конфигурация сетевого слоя: базовый URL, ключ доступа и таймауты.
 * Дата создания: 15-12-2026
 * Автор создания: Участник - 4
 *
 * @property baseUrl Базовый URL сервера API.
 * @property apiKey Ключ приложения для заголовка X-Api-Key.
 * @property connectTimeoutSec Таймаут подключения в секундах.
 * @property readTimeoutSec Таймаут чтения ответа в секундах.
 */
data class NetworkConfig(
    val baseUrl: String = "https://rebyte.fun",
    val apiKey: String = "imk_n-lUTo_B4Okn0DH1qrOnKZ7jeGv_tvivN4eS1a6G9JY",
    val connectTimeoutSec: Long = 15L,
    val readTimeoutSec: Long = 15L
)
