package ru.mobile.network.api

import kotlinx.serialization.json.JsonElement
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*
import ru.mobile.network.model.*

/**
 * Retrofit API со всеми 11 запросами + 3 дополнительных.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
internal interface ChampApi {
    @POST("api/v1/auth/login")
    suspend fun login(@Body req: LoginRequest): Response<ApiResponse<AuthDataDto>>

    @POST("api/v1/auth/register")
    suspend fun register(@Body req: RegisterRequest): Response<ApiResponse<AuthDataDto>>

    @POST("api/v1/auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    @GET("api/v1/users/me")
    suspend fun getMyProfile(): Response<ApiResponse<UserDto>>

    @GET("api/v1/users/{id}")
    suspend fun getUserProfile(@Path("id") id: String): Response<ApiResponse<UserDto>>

    @PATCH("api/v1/users/me")
    suspend fun updateProfile(@Body req: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    @POST("api/v1/games")
    suspend fun createGame(@Body req: CreateGameRequest): Response<ApiResponse<GameDto>>

    @GET("api/v1/games")
    suspend fun getGames(
        @Query("Status") status: String? = null,
        @Query("Category") category: String? = null,
        @Query("Mine") mine: Boolean? = null
    ): Response<ApiResponse<List<GameDto>>>

    @GET("api/v1/games/{id}")
    suspend fun getGameInfo(@Path("id") id: String): Response<ApiResponse<GameDto>>

    @POST("api/v1/games/{id}/join")
    suspend fun joinGame(@Path("id") id: String, @Body req: JoinGameRequest = JoinGameRequest()): Response<ApiResponse<GameDto>>

    @GET("api/v1/users/me/statistics")
    suspend fun getMyStatistics(@Query("tz") tz: String? = null): Response<ApiResponse<StatisticsDto>>

    @POST("api/v1/games/{id}/result")
    suspend fun submitGameResult(
        @Path("id") id: String,
        @Body req: SubmitResultRequest
    ): Response<ApiResponse<JsonElement>>

    @GET("api/v1/players/popular")
    suspend fun getPopularPlayers(@Query("limit") limit: Int = 10): Response<ApiResponse<List<UserDto>>>

    @GET("api/v1/arena/online")
    suspend fun getOnlinePlayers(): Response<ApiResponse<List<UserDto>>>

    @Multipart
    @PATCH("api/v1/users/me")
    suspend fun uploadAvatar(
        @Part avatar: MultipartBody.Part
    ): Response<ApiResponse<UserDto>>
}