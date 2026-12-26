package ru.mobile.network.client

import kotlinx.serialization.json.JsonElement
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import ru.mobile.network.api.ChampApi
import ru.mobile.network.model.*
import ru.mobile.network.result.NetworkResult
import ru.mobile.network.result.safeApiCall
import ru.mobile.network.session.SessionManager

/**
 * Контракты и реализации клиентов API.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
interface AuthClient {
    suspend fun login(req: LoginRequest): NetworkResult<ApiResponse<AuthDataDto>>
    suspend fun register(req: RegisterRequest): NetworkResult<ApiResponse<AuthDataDto>>
    suspend fun logout(): NetworkResult<ApiResponse<Unit>>
}

interface ProfileClient {
    suspend fun getMyProfile(): NetworkResult<ApiResponse<UserDto>>
    suspend fun getUserProfile(id: String): NetworkResult<ApiResponse<UserDto>>
    suspend fun updateProfile(req: UpdateProfileRequest): NetworkResult<ApiResponse<UserDto>>
    suspend fun getMyStatistics(tz: String? = null): NetworkResult<ApiResponse<StatisticsDto>>
    suspend fun getPopularPlayers(limit: Int = 10): NetworkResult<ApiResponse<List<UserDto>>>
    suspend fun getOnlinePlayers(): NetworkResult<ApiResponse<List<UserDto>>>
    suspend fun uploadAvatar(bytes: ByteArray, fileName: String = "avatar.jpg"): NetworkResult<ApiResponse<UserDto>>

}

interface GameClient {
    suspend fun createGame(req: CreateGameRequest): NetworkResult<ApiResponse<GameDto>>
    suspend fun getGames(status: String? = null, category: String? = null, mine: Boolean? = null): NetworkResult<ApiResponse<List<GameDto>>>
    suspend fun getGameInfo(id: String): NetworkResult<ApiResponse<GameDto>>
    suspend fun joinGame(id: String): NetworkResult<ApiResponse<GameDto>>
    suspend fun submitGameResult(id: String, req: SubmitResultRequest): NetworkResult<ApiResponse<JsonElement>>

}

internal class AuthClientImpl(
    private val api: ChampApi,
    private val session: SessionManager
) : AuthClient {
    override suspend fun login(req: LoginRequest) =
        safeApiCall("AuthClient", "Вход") { api.login(req) }.also {
            if (it is NetworkResult.Success) it.data.data?.token?.let(session::saveAccessToken)
        }

    override suspend fun register(req: RegisterRequest) =
        safeApiCall("AuthClient", "Регистрация") { api.register(req) }.also {
            if (it is NetworkResult.Success) it.data.data?.token?.let(session::saveAccessToken)
        }

    override suspend fun logout() =
        safeApiCall("AuthClient", "Выход") { api.logout() }.also {
            if (it is NetworkResult.Success) session.clearSession()
        }
}

internal class ProfileClientImpl(private val api: ChampApi) : ProfileClient {
    override suspend fun getMyProfile() = safeApiCall("ProfileClient", "Мой профиль") { api.getMyProfile() }
    override suspend fun getUserProfile(id: String) = safeApiCall("ProfileClient", "Профиль $id") { api.getUserProfile(id) }
    override suspend fun updateProfile(req: UpdateProfileRequest) = safeApiCall("ProfileClient", "Обновление профиля") { api.updateProfile(req) }
    override suspend fun getMyStatistics(tz: String?) = safeApiCall("ProfileClient", "Статистика") { api.getMyStatistics(tz) }
    override suspend fun getPopularPlayers(limit: Int) = safeApiCall("ProfileClient", "Популярные игроки") { api.getPopularPlayers(limit) }
    override suspend fun getOnlinePlayers() = safeApiCall("ProfileClient", "Онлайн игроки") { api.getOnlinePlayers() }
    override suspend fun uploadAvatar(bytes: ByteArray, fileName: String) =
        safeApiCall("ProfileClient", "Загрузка аватара") {
            val body = bytes.toRequestBody("image/jpeg".toMediaType())
            val part = MultipartBody.Part.createFormData("avatar", fileName, body)
            api.uploadAvatar(part)
        }

}

internal class GameClientImpl(private val api: ChampApi) : GameClient {
    override suspend fun createGame(req: CreateGameRequest) = safeApiCall("GameClient", "Создание игры") { api.createGame(req) }
    override suspend fun getGames(status: String?, category: String?, mine: Boolean?) = safeApiCall("GameClient", "Список игр") { api.getGames(status, category, mine) }
    override suspend fun getGameInfo(id: String) = safeApiCall("GameClient", "Детали игры $id") { api.getGameInfo(id) }
    override suspend fun joinGame(id: String) = safeApiCall("GameClient", "Вход в игру $id") { api.joinGame(id) }
    override suspend fun submitGameResult(id: String, req: SubmitResultRequest) =
        safeApiCall("GameClient", "Результат игры $id") { api.submitGameResult(id, req) }

}
