package ru.mobile.network.client

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import ru.mobile.network.api.ChampApiService
import ru.mobile.network.model.*
import ru.mobile.network.result.NetworkResult
import ru.mobile.network.result.safeApiCall
import ru.mobile.network.session.SessionManager
import java.io.File

/**
 * Контракт клиента авторизации и управления сессией (ISP).
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
interface AuthClient {
    /** Выполняет вход по email и паролю и сохраняет токен сессии. */
    suspend fun login(request: LoginRequest): NetworkResult<ApiResponse<AuthDataDto>>

    /** Регистрирует нового игрока и сохраняет токен сессии. */
    suspend fun register(request: RegisterRequest): NetworkResult<ApiResponse<AuthDataDto>>

    /** Завершает текущую сессию на сервере и очищает локальный токен. */
    suspend fun logout(): NetworkResult<ApiResponse<Unit>>
}

/**
 * Контракт клиента профиля и статистики пользователя (ISP).
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
interface ProfileClient {
    /** Возвращает данные профиля текущего авторизованного игрока. */
    suspend fun getMyProfile(): NetworkResult<ApiResponse<UserDto>>

    /** Возвращает данные профиля игрока по его идентификатору. */
    suspend fun getUserProfile(userId: String): NetworkResult<ApiResponse<UserDto>>

    /** Обновляет текстовые поля профиля текущего игрока. */
    suspend fun updateProfile(request: UpdateProfileRequest): NetworkResult<ApiResponse<UserDto>>

    /** Обновляет профиль и загружает файл аватара (JPEG/PNG). */
    suspend fun updateProfileWithAvatar(
        fullName: String?,
        username: String?,
        phone: String?,
        avatarFile: File?
    ): NetworkResult<ApiResponse<UserDto>>

    /** Возвращает недельную статистику текущего игрока. */
    suspend fun getMyStatistics(timeZone: String? = null): NetworkResult<ApiResponse<StatisticsDto>>
}

/**
 * Контракт клиента управления играми (ISP).
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
interface GameClient {
    /** Создаёт новую игру. */
    suspend fun createGame(request: CreateGameRequest): NetworkResult<ApiResponse<GameDto>>

    /** Возвращает список игр с опциональной фильтрацией. */
    suspend fun getGames(
        status: String? = null,
        category: String? = null,
        mine: Boolean? = null,
        order: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): NetworkResult<ApiResponse<List<GameDto>>>

    /** Возвращает подробную информацию об игре и пазл. */
    suspend fun getGameInfo(gameId: String): NetworkResult<ApiResponse<GameDto>>

    /** Подключает текущего игрока к игре. */
    suspend fun joinGame(gameId: String, notifyBeforeStart: Boolean = true): NetworkResult<ApiResponse<GameDto>>

    /** Отправляет результат завершения или выхода из игры. */
    suspend fun submitGameResult(gameId: String, request: SubmitResultRequest): NetworkResult<ApiResponse<GameDto>>
}

/**
 * Реализация клиента авторизации.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
internal class AuthClientImpl(
    private val api: ChampApiService,
    private val sessionManager: SessionManager
) : AuthClient {

    override suspend fun login(request: LoginRequest): NetworkResult<ApiResponse<AuthDataDto>> {
        val result = safeApiCall("AuthClient", "Авторизация") { api.login(request) }
        if (result is NetworkResult.Success) {
            result.data.data?.token?.let { sessionManager.saveAccessToken(it) }
        }
        return result
    }

    override suspend fun register(request: RegisterRequest): NetworkResult<ApiResponse<AuthDataDto>> {
        val result = safeApiCall("AuthClient", "Регистрация") { api.register(request) }
        if (result is NetworkResult.Success) {
            result.data.data?.token?.let { sessionManager.saveAccessToken(it) }
        }
        return result
    }

    override suspend fun logout(): NetworkResult<ApiResponse<Unit>> {
        val result = safeApiCall("AuthClient", "Выход из аккаунта") { api.logout() }
        if (result is NetworkResult.Success) {
            sessionManager.clearSession()
        }
        return result
    }
}

/**
 * Реализация клиента профиля и статистики.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
internal class ProfileClientImpl(
    private val api: ChampApiService
) : ProfileClient {

    override suspend fun getMyProfile() =
        safeApiCall("ProfileClient", "Получение своего профиля") { api.getMyProfile() }

    override suspend fun getUserProfile(userId: String) =
        safeApiCall("ProfileClient", "Получение профиля игрока $userId") { api.getUserProfile(userId) }

    override suspend fun updateProfile(request: UpdateProfileRequest) =
        safeApiCall("ProfileClient", "Изменение профиля") { api.updateProfile(request) }

    override suspend fun updateProfileWithAvatar(
        fullName: String?,
        username: String?,
        phone: String?,
        avatarFile: File?
    ): NetworkResult<ApiResponse<UserDto>> {
        val textType = "text/plain".toMediaTypeOrNull()
        val avatarPart = avatarFile?.let { file ->
            val reqFile = file.asRequestBody("image/*".toMediaTypeOrNull())
            MultipartBody.Part.createFormData("avatar", file.name, reqFile)
        }
        return safeApiCall("ProfileClient", "Обновление профиля с фото") {
            api.updateProfileMultipart(
                fullName = fullName?.toRequestBody(textType),
                username = username?.toRequestBody(textType),
                phone = phone?.toRequestBody(textType),
                avatar = avatarPart
            )
        }
    }

    override suspend fun getMyStatistics(timeZone: String?) =
        safeApiCall("ProfileClient", "Получение статистики") { api.getMyStatistics(timeZone) }
}

/**
 * Реализация клиента управления играми.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
internal class GameClientImpl(
    private val api: ChampApiService
) : GameClient {

    override suspend fun createGame(request: CreateGameRequest) =
        safeApiCall("GameClient", "Создание игры") { api.createGame(request) }

    override suspend fun getGames(
        status: String?,
        category: String?,
        mine: Boolean?,
        order: String?,
        page: Int?,
        limit: Int?
    ) = safeApiCall("GameClient", "Получение списка игр") {
        api.getGames(status, category, mine, order, page, limit)
    }

    override suspend fun getGameInfo(gameId: String) =
        safeApiCall("GameClient", "Информация об игре $gameId") { api.getGameInfo(gameId) }

    override suspend fun joinGame(gameId: String, notifyBeforeStart: Boolean) =
        safeApiCall("GameClient", "Подключение к игре $gameId") {
            api.joinGame(gameId, JoinGameRequest(notifyBeforeStart))
        }

    override suspend fun submitGameResult(gameId: String, request: SubmitResultRequest) =
        safeApiCall("GameClient", "Сохранение результата игры $gameId") {
            api.submitGameResult(gameId, request)
        }
}