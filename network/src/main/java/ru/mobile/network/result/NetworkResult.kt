package ru.mobile.network.result

import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Универсальная обёртка результата сетевого запроса.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val code: Int? = null) : NetworkResult<Nothing>()
}

/**
 * Выполняет сетевой запрос с единой обработкой ошибок и логированием через [AppLoger].
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 * @param tag Тег компонента для логов.
 * @param actionName Название выполняемой операции.
 * @param call Suspend-лямбда вызова Retrofit API.
 * @return Объект [NetworkResult.Success] с данными или [NetworkResult.Error] с описанием сбоя.
 */
suspend fun <T> safeApiCall(
    tag: String,
    actionName: String,
    call: suspend () -> Response<T>
): NetworkResult<T> {
    AppLoger.info(tag, actionName, "Старт запроса")
    return try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            AppLoger.debug(tag, actionName, "Успешно (код ${response.code()})")
            NetworkResult.Success(body)
        } else {
            val errorMsg = "Ошибка сервера (код ${response.code()})"
            AppLoger.error(tag, actionName, errorMsg)
            NetworkResult.Error(message = errorMsg, code = response.code())
        }
    } catch (e: IOException) {
        val msg = "Отсутствует соединение с сетью Интернет"
        AppLoger.error(tag, actionName, "$msg (${e.message})")
        NetworkResult.Error(message = msg)
    } catch (e: HttpException) {
        val msg = "Ошибка HTTP (код ${e.code()})"
        AppLoger.error(tag, actionName, "$msg (${e.message})")
        NetworkResult.Error(message = msg, code = e.code())
    } catch (e: Exception) {
        val msg = e.localizedMessage ?: "Неизвестная ошибка"
        AppLoger.error(tag, actionName, "Исключение ($msg)")
        NetworkResult.Error(message = msg)
    }
}
