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
 * Компактные юнит-тесты сетевого слоя на MockWebServer (Модуль Е).
 * Дата создания: 16-12-2026
 * Автор создания: Участник - 4
 */
class NetworkLayerTest {

    private lateinit var server: MockWebServer
    private lateinit var module: NetworkModule
    private var savedToken: String? = "init_token"

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        val session = object : SessionManager {
            override fun getAccessToken() = savedToken
            override fun saveAccessToken(token: String) { savedToken = token }
            override fun clearSession() { savedToken = null }
        }
        module = NetworkModule(NetworkConfig(server.url("/").toString(), "key_123"), session)
    }

    @After
    fun tearDown() = server.shutdown()

    private fun enqueue(body: String, code: Int = 200) =
        server.enqueue(MockResponse().setResponseCode(code).setBody(body))

    @Test
    fun `1_login`() = runTest {
        enqueue("""{"success":true,"data":{"token":"tok_1","user":{"id":"1"}}}""")
        val res = module.authClient.login(LoginRequest("a@b.ru", "123"))
        val req = server.takeRequest()

        assertEquals("/api/v1/auth/login", req.path)
        assertEquals("key_123", req.getHeader("X-Api-Key"))
        assertTrue(res is NetworkResult.Success)
        assertEquals("tok_1", savedToken)
    }

    @Test
    fun `2_register`() = runTest {
        enqueue("""{"success":true,"data":{"token":"tok_2","user":{"id":"2"}}}""")
        val res = module.authClient.register(RegisterRequest("Name", "nick", "+79990001122", "a@b.ru", "123", "123"))
        assertEquals("/api/v1/auth/register", server.takeRequest().path)
        assertTrue(res is NetworkResult.Success)
        assertEquals("tok_2", savedToken)
    }

    @Test
    fun `3_updateProfile`() = runTest {
        enqueue("""{"success":true,"data":{"id":"1","full_name":"New"}}""")
        val res = module.profileClient.updateProfile(UpdateProfileRequest(fullName = "New"))
        val req = server.takeRequest()

        assertEquals("PATCH", req.method)
        assertEquals("/api/v1/users/me", req.path)
        assertEquals("Bearer init_token", req.getHeader("Authorization"))
        assertEquals("New", (res as NetworkResult.Success).data.data?.fullName)
    }

    @Test
    fun `4_getUserProfile`() = runTest {
        enqueue("""{"success":true,"data":{"id":"123","full_name":"Alex"}}""")
        val res = module.profileClient.getUserProfile("123")
        assertEquals("/api/v1/users/123", server.takeRequest().path)
        assertEquals("123", (res as NetworkResult.Success).data.data?.id)
    }

    @Test
    fun `5_logout`() = runTest {
        enqueue("""{"success":true}""")
        val res = module.authClient.logout()
        assertEquals("/api/v1/auth/logout", server.takeRequest().path)
        assertTrue(res is NetworkResult.Success)
        assertNull(savedToken)
    }

    @Test
    fun `6_createGame`() = runTest {
        enqueue("""{"success":true,"data":{"id":"g1","name":"Game","category":"image"}}""")
        val res = module.gameClient.createGame(CreateGameRequest("Game", null, "image", 100.0, "2026-12-16T10:00:00Z", "2026-12-16T11:00:00Z"))
        assertEquals("/api/v1/games", server.takeRequest().path)
        assertEquals("g1", (res as NetworkResult.Success).data.data?.id)
    }

    @Test
    fun `7_getGames`() = runTest {
        enqueue("""{"success":true,"data":[{"id":"g1","name":"G1","category":"circle"}]}""")
        val res = module.gameClient.getGames(status = "scheduled")
        assertTrue(server.takeRequest().path!!.startsWith("/api/v1/games"))
        assertEquals(1, (res as NetworkResult.Success).data.data?.size)
    }

    @Test
    fun `8_getGameInfo`() = runTest {
        enqueue("""{"success":true,"data":{"id":"g1","name":"Info","category":"image"}}""")
        val res = module.gameClient.getGameInfo("g1")
        assertEquals("/api/v1/games/g1", server.takeRequest().path)
        assertEquals("Info", (res as NetworkResult.Success).data.data?.name)
    }

    @Test
    fun `9_joinGame`() = runTest {
        enqueue("""{"success":true,"data":{"id":"g1","name":"Info","category":"image"}}""")
        val res = module.gameClient.joinGame("g1")
        assertEquals("/api/v1/games/g1/join", server.takeRequest().path)
        assertTrue(res is NetworkResult.Success)
    }

    @Test
    fun `10_getStatistics`() = runTest {
        enqueue("""{"success":true,"data":{"earnings":500.0}}""")
        val res = module.profileClient.getMyStatistics("UTC")
        assertEquals("/api/v1/users/me/statistics?tz=UTC", server.takeRequest().path)
        assertEquals(500.0, (res as NetworkResult.Success).data.data?.earnings ?: 0.0, 0.01)
    }

    @Test
    fun `11_submitGameResult`() = runTest {
        enqueue("""{"success":true,"data":{"id":"g1","name":"Info","category":"circle","status":"finished"}}""")
        val res = module.gameClient.submitGameResult("g1", SubmitResultRequest("completed", 12000L, 5))
        assertEquals("/api/v1/games/g1/result", server.takeRequest().path)
        assertEquals("finished", (res as NetworkResult.Success).data.data?.status)
    }

    @Test
    fun `12_serverError500`() = runTest {
        enqueue("""{"success":false}""", code = 500)
        val res = module.profileClient.getMyProfile()
        assertTrue(res is NetworkResult.Error)
        assertEquals(500, (res as NetworkResult.Error).code)
    }
}