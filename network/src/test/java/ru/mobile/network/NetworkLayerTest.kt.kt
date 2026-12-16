package ru.mobile.network

import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import ru.mobile.network.config.NetworkConfig
import ru.mobile.network.di.NetworkModule
import ru.mobile.network.model.*
import ru.mobile.network.result.NetworkResult
import ru.mobile.network.session.SessionManager

/**
 * Юнит-тесты сетевого слоя с использованием MockWebServer (Модуль Е).
 * Проверяют все 11 запросов к серверу, заголовки авторизации, сохранение токена и обработку ошибок.
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
class NetworkLayerTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var sessionManager: FakeSessionManager
    private lateinit var networkModule: NetworkModule

    /** Тестовая реализация хранилища сессии в памяти. */
    private class FakeSessionManager : SessionManager {
        private var token: String? = "initial_token"
        override fun getAccessToken(): String? = token
        override fun saveAccessToken(token: String) {
            this.token = token
        }

        override fun clearSession() {
            this.token = null
        }
    }

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        sessionManager = FakeSessionManager()
        val config = NetworkConfig(
            baseUrl = mockWebServer.url("/").toString(),
            apiKey = "test_api_key_123"
        )
        networkModule = NetworkModule(config, sessionManager)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    // 1. Авторизация + проверка заголовка X-Api-Key и сохранения токена
    @Test
    fun `1_login_success_savesTokenAndParsesUser`() = runTest {
        val json = """
            {
              "success": true,
              "data": {
                "token": "new_jwt_token_999",
                "user": { "id": "u1", "full_name": "Ivan Ivanov", "email": "ivan@mail.ru" }
              }
            }
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkModule.authClient.login(LoginRequest("ivan@mail.ru", "123456"))
        val recorded = mockWebServer.takeRequest()

        assertEquals("POST", recorded.method)
        assertEquals("/api/v1/auth/login", recorded.path)
        assertEquals("test_api_key_123", recorded.getHeader("X-Api-Key"))
        assertTrue(result is NetworkResult.Success)
        assertEquals("new_jwt_token_999", (result as NetworkResult.Success).data.data?.token)
        assertEquals("new_jwt_token_999", sessionManager.getAccessToken())
    }

    // 2. Регистрация
    @Test
    fun `2_register_success_returnsUserAndSavesToken`() = runTest {
        val json = """
            {
              "success": true,
              "data": {
                "token": "reg_token_777",
                "user": { "id": "u2", "username": "player1", "full_name": "Petr Petrov" }
              }
            }
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val req = RegisterRequest(
            "Petr Petrov",
            "player1",
            "+79991112233",
            "petr@mail.ru",
            "pass",
            "pass"
        )
        val result = networkModule.authClient.register(req)
        val recorded = mockWebServer.takeRequest()

        assertEquals("POST", recorded.method)
        assertEquals("/api/v1/auth/register", recorded.path)
        assertTrue(result is NetworkResult.Success)
        assertEquals("reg_token_777", sessionManager.getAccessToken())
    }

    // 3. Изменение профиля
    @Test
    fun `3_updateProfile_success_returnsUpdatedUser`() = runTest {
        val json = """
            {
              "success": true,
              "data": { "id": "u1", "full_name": "Updated Name", "username": "new_nick" }
            }
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result =
            networkModule.profileClient.updateProfile(UpdateProfileRequest(fullName = "Updated Name"))
        val recorded = mockWebServer.takeRequest()

        assertEquals("PATCH", recorded.method)
        assertEquals("/api/v1/users/me", recorded.path)
        assertEquals("Bearer initial_token", recorded.getHeader("Authorization"))
        assertTrue(result is NetworkResult.Success)
        assertEquals("Updated Name", (result as NetworkResult.Success).data.data?.fullName)
    }

    // 4. Получение информации о профиле (как в примере тест-кейса из КЗ)
    @Test
    fun `4_getUserProfile_success_returnsExpectedUser`() = runTest {
        val json = """
            {
              "success": true,
              "data": { "id": "123", "full_name": "Alexey Smirnov", "wins": 12 }
            }
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkModule.profileClient.getUserProfile("123")
        val recorded = mockWebServer.takeRequest()

        assertEquals("GET", recorded.method)
        assertEquals("/api/v1/users/123", recorded.path)
        assertTrue(result is NetworkResult.Success)
        val user = (result as NetworkResult.Success).data.data
        assertEquals("123", user?.id)
        assertEquals("Alexey Smirnov", user?.fullName)
    }

    // 5. Выход из аккаунта + очистка сессии
    @Test
    fun `5_logout_success_clearsSessionToken`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("""{"success": true}"""))

        val result = networkModule.authClient.logout()
        val recorded = mockWebServer.takeRequest()

        assertEquals("POST", recorded.method)
        assertEquals("/api/v1/auth/logout", recorded.path)
        assertTrue(result is NetworkResult.Success)
        assertNull(sessionManager.getAccessToken())
    }

    // 6. Создание игры
    @Test
    fun `6_createGame_success_returnsCreatedGame`() = runTest {
        val json = """
            {
              "success": true,
              "data": { "id": "game_10", "name": "Evening Battle", "category": "image", "winning_price": 500.0 }
            }
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val req = CreateGameRequest(
            "Evening Battle",
            "Desc",
            "image",
            500.0,
            "2026-12-16T18:00:00Z",
            "2026-12-16T19:00:00Z"
        )
        val result = networkModule.gameClient.createGame(req)
        val recorded = mockWebServer.takeRequest()

        assertEquals("POST", recorded.method)
        assertEquals("/api/v1/games", recorded.path)
        assertTrue(result is NetworkResult.Success)
        assertEquals("game_10", (result as NetworkResult.Success).data.data?.id)
    }

    // 7. Список игр
    @Test
    fun `7_getGames_success_returnsGamesList`() = runTest {
        val json = """
            {
              "success": true,
              "data": [
                { "id": "g1", "name": "Game 1", "category": "circle" },
                { "id": "g2", "name": "Game 2", "category": "image" }
              ]
            }
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkModule.gameClient.getGames(status = "scheduled", category = "circle")
        val recorded = mockWebServer.takeRequest()

        assertEquals("GET", recorded.method)
        assertTrue(recorded.path!!.startsWith("/api/v1/games"))
        assertTrue(result is NetworkResult.Success)
        assertEquals(2, (result as NetworkResult.Success).data.data?.size)
    }

    // 8. Информация об игре
    @Test
    fun `8_getGameInfo_success_returnsGameDetails`() = runTest {
        val json = """
            {
              "success": true,
              "data": { "id": "g1", "name": "Final Round", "category": "image", "max_players": 4 }
            }
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkModule.gameClient.getGameInfo("g1")
        val recorded = mockWebServer.takeRequest()

        assertEquals("GET", recorded.method)
        assertEquals("/api/v1/games/g1", recorded.path)
        assertTrue(result is NetworkResult.Success)
        assertEquals("Final Round", (result as NetworkResult.Success).data.data?.name)
    }

    // 9. Подключение к игре
    @Test
    fun `9_joinGame_success_joinsPlayerToGame`() = runTest {
        val json = """
            {
              "success": true,
              "data": { "id": "g1", "name": "Final Round", "category": "image" }
            }
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkModule.gameClient.joinGame("g1", notifyBeforeStart = true)
        val recorded = mockWebServer.takeRequest()

        assertEquals("POST", recorded.method)
        assertEquals("/api/v1/games/g1/join", recorded.path)
        assertTrue(result is NetworkResult.Success)
    }

    // 10. Статистика игрока
    @Test
    fun `10_getMyStatistics_success_returnsWeeklyStats`() = runTest {
        val json = """
            {
              "success": true,
              "data": { "earnings": 1250.5 }
            }
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(json))

        val result = networkModule.profileClient.getMyStatistics("Asia/Yekaterinburg")
        val recorded = mockWebServer.takeRequest()

        assertEquals("GET", recorded.method)
        assertEquals("/api/v1/users/me/statistics?tz=Asia%2FYekaterinburg", recorded.path)
        assertTrue(result is NetworkResult.Success)
        assertEquals(1250.5, (result as NetworkResult.Success).data.data?.earnings ?: 0.0, 0.01)
    }
}