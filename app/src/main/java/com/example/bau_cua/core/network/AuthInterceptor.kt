package com.example.bau_cua.core.network

import com.example.bau_cua.core.datastore.PreferencesStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val preferencesStore: PreferencesStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        // Skip auth for login/register endpoints
        if (request.url.encodedPath.contains("/auth/login") || 
            request.url.encodedPath.contains("/auth/register") ||
            request.url.encodedPath.contains("/auth/refresh")) {
            return chain.proceed(request)
        }

        val token = runBlocking { preferencesStore.accessToken.first() }
        
        return if (!token.isNullOrEmpty()) {
            val newRequest = request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
            chain.proceed(newRequest)
        } else {
            chain.proceed(request)
        }
    }
}
