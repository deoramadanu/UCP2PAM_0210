package com.ternakku.app.data.repository

import com.ternakku.app.data.local.SessionManager
import com.ternakku.app.data.model.LoginRequest
import com.ternakku.app.data.model.RegisterRequest
import com.ternakku.app.data.model.UserDto
import com.ternakku.app.data.remote.RetrofitClient

class AuthRepository(
    private val retrofitClient: RetrofitClient,
    private val sessionManager: SessionManager
) {
    suspend fun login(email: String, password: String): ApiResult<UserDto> {
        return try {
            val response = retrofitClient.getService().login(
                LoginRequest(email = email.trim(), password = password)
            )
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                sessionManager.saveSession(
                    token = body.token,
                    userId = body.user.id,
                    username = body.user.username,
                    email = body.user.email ?: email.trim()
                )
                ApiResult.Success(body.user, body.message)
            } else {
                ErrorParser.parseHttpError(response)
            }
        } catch (e: Exception) {
            ErrorParser.parseException(e)
        }
    }

    suspend fun register(username: String, email: String, password: String): ApiResult<UserDto?> {
        return try {
            val response = retrofitClient.getService().register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                ApiResult.Success(body.data, body.message)
            } else {
                ErrorParser.parseHttpError(response)
            }
        } catch (e: Exception) {
            ErrorParser.parseException(e)
        }
    }

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    fun getCurrentUsername(): String = sessionManager.getUsername()

    fun getCurrentEmail(): String = sessionManager.getEmail()

    fun getBaseUrl(): String = sessionManager.getBaseUrl()

    fun saveBaseUrl(url: String) = sessionManager.saveBaseUrl(url)

    fun logout() {
        sessionManager.clearSession()
    }
}
