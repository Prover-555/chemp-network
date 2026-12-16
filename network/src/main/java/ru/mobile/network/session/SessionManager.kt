package ru.mobile.network.session

/**
 * Контракт хранилища токена сессии (DIP).
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
interface SessionManager {
    fun getAccessToken(): String?
    fun saveAccessToken(token: String)
    fun clearSession()
}
