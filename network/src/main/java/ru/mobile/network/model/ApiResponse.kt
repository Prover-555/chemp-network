package ru.mobile.network.model

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/**
 * Модели запросов и ответов Champ API v1.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
data class ApiResponse<T>(
    val success: Boolean = false,
    val data: T? = null,
    val error: ApiError? = null
)

data class ApiError(val code: String? = null, val message: String? = null)

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    val username: String,
    val phone: String,
    val email: String,
    val password: String,
    @SerializedName("confirm_password") val confirmPassword: String
)

data class UpdateProfileRequest(
    @SerializedName("full_name") val fullName: String? = null,
    val username: String? = null,
    val phone: String? = null
)

data class CreateGameRequest(
    val name: String,
    val description: String? = null,
    val category: String,
    @SerializedName("winning_price") val winningPrice: Double,
    @SerializedName("starts_at") val startsAt: String,
    @SerializedName("ends_at") val endsAt: String,
    @SerializedName("max_players") val maxPlayers: Int = 5,
    @SerializedName("notify_before_start") val notifyBeforeStart: Boolean = false,
    val arena: Boolean = false
)

data class JoinGameRequest(@SerializedName("notify_before_start") val notifyBeforeStart: Boolean = true)

data class SubmitResultRequest(
    @SerializedName("result_status") val resultStatus: String,
    @SerializedName("time_ms") val timeMs: Long? = null,
    @SerializedName("moves_count") val movesCount: Int = 0
)

data class AuthDataDto(val token: String, val user: UserDto? = null)

data class UserDto(
    val id: String,
    @SerializedName("full_name") val fullName: String? = null,
    val username: String? = null,
    val email: String? = null,
    val phone: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    val wins: Int = 0,
    @SerializedName("games_played") val gamesPlayed: Int = 0,
    val earnings: Double = 0.0
)

data class GameDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val category: String,
    val status: String? = null,
    @SerializedName("winning_price") val winningPrice: Double = 0.0,
    @SerializedName("starts_at") val startsAt: String? = null,
    @SerializedName("ends_at") val endsAt: String? = null,
    @SerializedName("max_players") val maxPlayers: Int = 5,
    val players: List<UserDto> = emptyList(),
    val puzzle: JsonElement? = null
)

data class StatisticsDto(
    val earnings: Double = 0.0,
    @SerializedName("played_games") val playedGames: JsonElement? = null,
    @SerializedName("scheduled_games") val scheduledGames: JsonElement? = null,
    val days: List<JsonElement> = emptyList()
)