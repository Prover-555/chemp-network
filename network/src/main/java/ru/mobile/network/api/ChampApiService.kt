package ru.mobile.network.api

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*
import ru.mobile.network.model.*

/**
 * Retrofit-интерфейс со всеми 11 эндпоинтами Champ API v1.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
internal interface ChampApiService {

    // 1. Авторизация
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthDataDto>>

    // 2. Регистрация
    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthDataDto>>

    // 3. Выход
    @POST("api/v1/auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    // 4. Получение информации о своём профиле
    @GET("api/v1/users/me")
    suspend fun getMyProfile(): Response<ApiResponse<UserDto>>

    // 4.1 Получение информации о профиле любого игрока по ID
    @GET("api/v1/users/{id}")
    suspend fun getUserProfile(@Path("id") userId: String): Response<ApiResponse<UserDto>>

    // 5. Изменение профиля (JSON)
    @PATCH("api/v1/users/me")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    // 5.1 Изменение профиля с загрузкой фото (multipart/form-data)
    @Multipart
    @PATCH("api/v1/users/me")
    suspend fun updateProfileMultipart(
        @Part("full_name") fullName: RequestBody?,
        @Part("username") username: RequestBody?,
        @Part("phone") phone: RequestBody?,
        @Part avatar: MultipartBody.Part?
    ): Response<ApiResponse<UserDto>>

    // 6. Создание игры
    @POST("api/v1/games")
    suspend fun createGame(@Body request: CreateGameRequest): Response<ApiResponse<GameDto>>

    // 7. Список игр
    @GET("api/v1/games")
    suspend fun getGames(
        @Query("Status") status: String? = null,
        @Query("Category") category: String? = null,
        @Query("Mine") mine: Boolean? = null,
        @Query("Order") order: String? = null,
        @Query("Page") page: Int? = null,
        @Query("Limit") limit: Int? = null
    ): Response<ApiResponse<List<GameDto>>>

    // 8. Информация об игре
    @GET("api/v1/games/{id}")
    suspend fun getGameInfo(@Path("id") gameId: String): Response<ApiResponse<GameDto>>

    // 9. Подключение к игре
    @POST("api/v1/games/{id}/join")
    suspend fun joinGame(
        @Path("id") gameId: String,
        @Body request: JoinGameRequest = JoinGameRequest()
    ): Response<ApiResponse<GameDto>>

    // 10. Статистика игрока за текущую неделю
    @GET("api/v1/users/me/statistics")
    suspend fun getMyStatistics(@Query("tz") timeZone: String? = null): Response<ApiResponse<StatisticsDto>>

    // 11. Сохранение результата игры
    @POST("api/v1/games/{id}/result")
    suspend fun submitGameResult(
        @Path("id") gameId: String,
        @Body request: SubmitResultRequest
    ): Response<ApiResponse<GameDto>>
}
