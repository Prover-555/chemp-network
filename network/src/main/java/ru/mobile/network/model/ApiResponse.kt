package ru.mobile.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * Модели запросов и ответов.
 * Дата создания: 17-12-2026
 * Автор создания: Участник - 4
 */
@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val data: T? = null,
    val error: ApiError? = null
)

@Serializable
data class ApiError(val code: String? = null, val message: String? = null)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(
    @SerialName("full_name") val fullName: String,
    val username: String,
    val phone: String,
    val email: String,
    val password: String,
    @SerialName("confirm_password") val confirmPassword: String
)

@Serializable
data class UpdateProfileRequest(
    @SerialName("full_name") val fullName: String? = null,
    val username: String? = null,
    val phone: String? = null
)

@Serializable
data class CreateGameRequest(
    val name: String,
    val description: String? = null,
    val category: String,
    @SerialName("winning_price") val winningPrice: Double,
    @SerialName("starts_at") val startsAt: String,
    @SerialName("ends_at") val endsAt: String,
    @SerialName("max_players") val maxPlayers: Int = 5,
    @SerialName("notify_before_start") val notifyBeforeStart: Boolean = false,
    val arena: Boolean = false
)

@Serializable
data class JoinGameRequest(@SerialName("notify_before_start") val notifyBeforeStart: Boolean = true)

@Serializable
data class SubmitResultRequest(
    @SerialName("result_status") val resultStatus: String,
    @SerialName("time_ms") val timeMs: Long? = null,
    @SerialName("moves_count") val movesCount: Int = 0
)

@Serializable
data class AuthDataDto(val token: String, val user: UserDto? = null)

@Serializable
data class UserDto(
    val id: String,
    @SerialName("full_name") val fullName: String? = null,
    val username: String? = null,
    val email: String? = null,
    val phone: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val wins: Int = 0,
    @SerialName("games_played") val gamesPlayed: Int = 0,
    val earnings: Double = 0.0
)

@Serializable
data class GameDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val category: String,
    val status: String? = null,
    @SerialName("winning_price") val winningPrice: Double = 0.0,
    @SerialName("starts_at") val startsAt: String? = null,
    @SerialName("ends_at") val endsAt: String? = null,
    @SerialName("max_players") val maxPlayers: Int = 5,
    val players: List<UserDto> = emptyList(),
    val puzzle: JsonElement? = null
)

@Serializable
data class PlayedGamesDto(
    val circle: Int = 0,
    val image: Int = 0
)

@Serializable
data class DayStatDto(
    val day: String = "",
    val count: Int = 0
)

@Serializable
data class StatisticsDto(
    val earnings: EarningsDto = EarningsDto(),
    @SerialName("played_games") val playedGames: PlayedGamesDto = PlayedGamesDto(),
    @SerialName("scheduled_games") val scheduledGames: JsonElement? = null,
    val days: List<DayStatDto> = emptyList()
)

@Serializable
data class EarningsDto(
    val total: Double = 0.0,
    @SerialName("by_day") val byDay: List<JsonElement> = emptyList()
)


