package com.example.bau_cua.core.network

import com.example.bau_cua.core.datastore.PreferencesStore
import com.example.bau_cua.core.network.api.AuthApiService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider

class TokenAuthenticator @Inject constructor(
    private val preferencesStore: PreferencesStore,
    private val authApiServiceProvider: Provider<AuthApiService>
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val refreshToken = runBlocking { preferencesStore.refreshToken.first() }
        
        if (refreshToken.isNullOrEmpty()) {
            return null // No refresh token, give up
        }

        // Call sync api to refresh token
        // Note: the backend /auth/refresh requires the refresh token. We can send it in Authorization header or body depending on API design.
        // According to requirements/design, assuming the refresh endpoint uses the Authorization header with Bearer {refresh_token} or similar.
        // Let's create a new request for the refresh API explicitly here or use AuthApiService.
        
        // Wait! If the original request was already trying to refresh and failed with 401, don't loop
        if (response.request.url.encodedPath.contains("/auth/refresh")) {
            runBlocking { preferencesStore.clearAll() }
            return null
        }

        val authApiService = authApiServiceProvider.get()
        
        try {
            val refreshResponse = authApiService.refreshTokenSync("Bearer $refreshToken").execute()
            if (refreshResponse.isSuccessful) {
                val newTokens = refreshResponse.body()
                if (newTokens != null) {
                    runBlocking { 
                        preferencesStore.saveTokens(newTokens.accessToken, newTokens.refreshToken) 
                    }
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer ${newTokens.accessToken}")
                        .build()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // If refresh fails, clear tokens so user is logged out
        runBlocking { preferencesStore.clearAll() }
        return null
    }
}
