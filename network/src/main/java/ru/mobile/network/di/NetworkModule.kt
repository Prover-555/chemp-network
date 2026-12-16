package ru.mobile.network.di

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.mobile.network.api.ChampApi
import ru.mobile.network.client.*
import ru.mobile.network.config.NetworkConfig
import ru.mobile.network.session.SessionManager

/**
 * Фабрика инициализации сетевого слоя и предоставления клиентов (DI).
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
class NetworkModule(config: NetworkConfig, session: SessionManager) {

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
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ChampApi::class.java)

    val authClient: AuthClient = AuthClientImpl(api, session)
    val profileClient: ProfileClient = ProfileClientImpl(api)
    val gameClient: GameClient = GameClientImpl(api)
}
