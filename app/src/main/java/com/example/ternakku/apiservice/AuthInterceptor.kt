package com.example.ternakku.apiservice

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val requestAsli = chain.request()
        val jalurUrl = requestAsli.url.encodedPath

        if (jalurUrl.contains("/auth/login") || jalurUrl.contains("/auth/register")) {
            return chain.proceed(requestAsli)
        }

        val token = tokenManager.ambilToken()
        val requestBaru = if (!token.isNullOrBlank()) {
            requestAsli.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            requestAsli
        }

        return chain.proceed(requestBaru)
    }
}