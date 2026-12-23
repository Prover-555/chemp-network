package ru.mobile.network.di

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import ru.mobile.network.api.ChampApi
import ru.mobile.network.client.*
import ru.mobile.network.config.NetworkConfig
import ru.mobile.network.session.SessionManager

/**
 * Класс для создания и настройки клиентов.
 * Дата создания: 17-12-2026
 * Автор создания: Участник - 4
 */
class NetworkModule(config: NetworkConfig, session: SessionManager) {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val req = chain.request().newBuilder().apply {
                if (config.apiKey.isNotEmpty()) addHeader("X-Api-Key", config.apiKey)
                session.getAccessToken()?.let { addHeader("Authorization", "Bearer $it") }
            }.build()
            chain.proceed(req)
        }.build()

    private val api: ChampApi = Retrofit.Builder()
        .baseUrl(config.baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ChampApi::class.java)

    // Клиент для отправки запросов авторизации, регистрации и выхода.
    val authClient: AuthClient = AuthClientImpl(api, session)

    // Клиент для получения, редактирования профиля и статистики игрока.
    val profileClient: ProfileClient = ProfileClientImpl(api)

    // Клиент для создания, поиска и прохождения игр.
    val gameClient: GameClient = GameClientImpl(api)

}