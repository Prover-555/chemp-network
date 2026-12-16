package ru.mobile.network.session

/**
 * Абстракция для хранения и получения токена авторизации пользователя.
 * Дата создания: 15-12-2026
 * Автор создания: Участник - 4
 */
interface SessionManager {
    /** Возвращает текущий токен доступа или null, если пользователь не авторизован. */
    fun getAccessToken(): String?

    /** Сохраняет новый токен доступа. */
    fun saveAccessToken(token: String)

    /** Очищает данные текущей сессии при выходе. */
    fun clearSession()
}
