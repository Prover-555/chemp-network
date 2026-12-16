package ru.mobile.network.model

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/**
 * Единая обёртка всех ответов сервера Champ API: { success, data, meta, error }.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("data") val data: T? = null,
    @SerializedName("meta") val meta: MetaDto? = null,
    @SerializedName("error") val error: ApiErrorDto? = null
)

/** Метаданные пагинации списка. */
data class MetaDto(
    @SerializedName("page") val page: Int? = null,
    @SerializedName("limit") val limit: Int? = null,
    @SerializedName("total") val total: Int? = null
)

/** Модель ошибки от сервера. */
data class ApiErrorDto(
    @SerializedName("code") val code: String? = null,
    @SerializedName("message") val message: String? = null
)

/** Запрос на авторизацию (POST /api/v1/auth/login). */
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

/** Запрос на регистрацию (POST /api/v1/auth/register). */
data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("username") val username: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("confirm_password") val confirmPassword: String
)

/** Запрос на редактирование профиля (PATCH /api/v1/users/me). */
data class UpdateProfileRequest(
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("username") val username: String? = null,
    @SerializedName("phone") val phone: String? = null
)

/** Запрос на создание игры (POST /api/v1/games). */
data class CreateGameRequest(
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("category") val category: String, // "image" или "circle"
    @SerializedName("winning_price") val winningPrice: Double,
    @SerializedName("starts_at") val startsAt: String, // ISO-8601 UTC
    @SerializedName("ends_at") val endsAt: String,     // ISO-8601 UTC
    @SerializedName("max_players") val maxPlayers: Int = 5,
    @SerializedName("notify_before_start") val notifyBeforeStart: Boolean = false,
    @SerializedName("arena") val arena: Boolean = false
)

/** Запрос на подключение к игре (POST /api/v1/games/{id}/join). */
data class JoinGameRequest(
    @SerializedName("notify_before_start") val notifyBeforeStart: Boolean = true
)

/** Запрос на сохранение результата игры (POST /api/v1/games/{id}/result). */
data class SubmitResultRequest(
    @SerializedName("result_status") val resultStatus: String, // "completed" или "abandoned"
    @SerializedName("time_ms") val timeMs: Long? = null,
    @SerializedName("moves_count") val movesCount: Int = 0
)

/** Ответ авторизации и регистрации (токен сессии и данные пользователя). */
data class AuthDataDto(
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: UserDto? = null
)

/** Модель профиля игрока. */
data class UserDto(
    @SerializedName("id") val id: String,
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("username") val username: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    @SerializedName("wins") val wins: Int = 0,
    @SerializedName("games_played") val gamesPlayed: Int = 0,
    @SerializedName("earnings") val earnings: Double = 0.0
)

/** Модель игры и её деталей. */
data class GameDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("category") val category: String,
    @SerializedName("status") val status: String? = null,
    @SerializedName("winning_price") val winningPrice: Double = 0.0,
    @SerializedName("starts_at") val startsAt: String? = null,
    @SerializedName("ends_at") val endsAt: String? = null,
    @SerializedName("max_players") val maxPlayers: Int = 5,
    @SerializedName("players") val players: List<UserDto> = emptyList(),
    @SerializedName("puzzle") val puzzle: JsonElement? = null
)

/** Модель статистики игрока за текущую неделю. */
data class StatisticsDto(
    @SerializedName("earnings") val earnings: Double = 0.0,
    @SerializedName("played_games") val playedGames: JsonElement? = null,
    @SerializedName("scheduled_games") val scheduledGames: JsonElement? = null,
    @SerializedName("days") val days: List<JsonElement> = emptyList()
)
