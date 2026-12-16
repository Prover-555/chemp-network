package ru.mobile.network.di

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.mobile.network.api.ChampApiService
import ru.mobile.network.client.*
import ru.mobile.network.config.NetworkConfig
import ru.mobile.network.session.SessionManager
import java.util.concurrent.TimeUnit

/**
 * Точка сборки сетевой библиотеки: инициализирует OkHttp, Retrofit и предоставляет интерфейсы клиентов.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
class NetworkModule(
    private val config: NetworkConfig,
    private val sessionManager: SessionManager
) {
    private val authInterceptor = Interceptor { chain ->
        val builder = chain.request().newBuilder()
        if (config.apiKey.isNotEmpty()) {
            builder.addHeader("X-Api-Key", config.apiKey)
        }
        sessionManager.getAccessToken()?.let { token ->
            builder.addHeader("Authorization", "Bearer $token")
        }
        chain.proceed(builder.build())
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .connectTimeout(config.connectTimeoutSec, TimeUnit.SECONDS)
        .readTimeout(config.readTimeoutSec, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(config.baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService: ChampApiService = retrofit.create(ChampApiService::class.java)

    /** Клиент авторизации и регистрации. */
    val authClient: AuthClient = AuthClientImpl(apiService, sessionManager)

    /** Клиент профиля и статистики игрока. */
    val profileClient: ProfileClient = ProfileClientImpl(apiService)

    /** Клиент создания, поиска и прохождения игр. */
    val gameClient: GameClient = GameClientImpl(apiService)
}
