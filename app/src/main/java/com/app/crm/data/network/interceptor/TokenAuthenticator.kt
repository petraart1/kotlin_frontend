package com.app.crm.data.network.interceptor

import com.app.crm.data.local.TokenStorage
import com.app.crm.data.network.dto.AuthResponse
import com.google.gson.Gson
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenStorage: TokenStorage,
    private val gson: Gson,
    private val baseUrl: String,
    @Named("unauthenticatedClient")
    private val okHttpClient: OkHttpClient
) : Authenticator {

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        val currentToken = tokenStorage.accessToken

        if (response.request.header("Authorization") != "Bearer $currentToken") {
            return response.request.newBuilder()
                .header("Authorization", "Bearer ${tokenStorage.accessToken}")
                .build()
        }

        val refreshToken = tokenStorage.refreshToken
        if (refreshToken == null) {
            tokenStorage.clear()
            return null
        }

        val updatedToken = refreshToken(refreshToken)

        return if (updatedToken != null) {
            response.request.newBuilder()
                .header("Authorization", "Bearer $updatedToken")
                .build()
        } else {
            tokenStorage.clear()
            null
        }
    }

    private fun refreshToken(refreshToken: String): String? {
        val json = JSONObject().put("refreshToken", refreshToken).toString()
        val body = json.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("${baseUrl}auth/refresh")
            .post(body)
            .build()

        return try {
            val response = okHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val bodyString = response.body?.string() ?: return null
                val authResponse = gson.fromJson(bodyString, AuthResponse::class.java)

                tokenStorage.accessToken = authResponse.accessToken
                tokenStorage.refreshToken = authResponse.refreshToken
                authResponse.accessToken
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}