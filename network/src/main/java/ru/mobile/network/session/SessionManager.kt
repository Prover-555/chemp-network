package ru.mobile.network.session

/**
 * Интерфейс для сохранения и получения токена авторизации пользователя.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
interface SessionManager {
    fun getAccessToken(): String?
    fun saveAccessToken(token: String)
    fun clearSession()
}
