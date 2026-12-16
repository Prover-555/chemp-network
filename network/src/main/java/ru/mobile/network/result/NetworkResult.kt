package ru.mobile.network.result

import android.util.Log
import retrofit2.Response
import java.io.IOException

/**
 * Обёртка результата сетевого запроса с единой обработкой ошибок и логированием.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val code: Int? = null) : NetworkResult<Nothing>()
}

internal suspend fun <T> safeApiCall(
    tag: String,
    event: String,
    call: suspend () -> Response<T>
): NetworkResult<T> {
    Log.i(tag, "[$tag]: $event — Старт запроса")
    return try {
        val res = call()
        val body = res.body()
        if (res.isSuccessful && body != null) {
            Log.d(tag, "[$tag]: $event — Успешно (код ${res.code()})")
            NetworkResult.Success(body)
        } else {
            val msg = "Ошибка сервера (код ${res.code()})"
            Log.e(tag, "[$tag]: $event — $msg")
            NetworkResult.Error(msg, res.code())
        }
    } catch (e: IOException) {
        val msg = "Нет соединения с Интернетом"
        Log.e(tag, "[$tag]: $event — $msg")
        NetworkResult.Error(msg)
    } catch (e: Exception) {
        val msg = e.localizedMessage ?: "Ошибка сети"
        Log.e(tag, "[$tag]: $event — $msg")
        NetworkResult.Error(msg)
    }
}