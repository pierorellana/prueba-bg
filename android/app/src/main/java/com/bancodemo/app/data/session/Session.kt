package com.bancodemo.app.data.session

import com.bancodemo.app.data.apiCall
import com.bancodemo.app.data.remote.BancoDemoApi
import com.bancodemo.app.data.remote.LoginRequestDto
import okhttp3.Interceptor
import okhttp3.Response

/** Sesión ficticia en memoria. El token solo identifica la demo; no es un mecanismo de seguridad. */
class SessionStore {
    @Volatile
    var accessToken: String? = null
        private set

    @Volatile
    var displayName: String? = null
        private set

    fun start(token: String, name: String) {
        accessToken = token
        displayName = name
    }

    fun clear() {
        accessToken = null
        displayName = null
    }
}

class AuthInterceptor(private val tokenProvider: () -> String?) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider() ?: return chain.proceed(chain.request())
        return chain.proceed(chain.request().newBuilder().header("Authorization", "Bearer $token").build())
    }
}

interface SessionRepository {
    suspend fun login(username: String, password: String)
}

class DefaultSessionRepository(
    private val api: BancoDemoApi,
    private val store: SessionStore,
) : SessionRepository {
    override suspend fun login(username: String, password: String) {
        val response = apiCall { api.login(LoginRequestDto(username, password)) }
        store.start(response.accessToken, response.user.displayName)
    }
}
