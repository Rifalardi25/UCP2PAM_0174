package com.example.ternakku.repositori

import android.app.Application
import android.content.Context
import com.example.ternakku.apiservice.AuthInterceptor
import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.apiservice.TokenManager
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val tokenManager: TokenManager
    val repositoryTernak: RepositoryTernak
}

class DefaultContainerApp(
    private val context: Context
) : ContainerApp {

    private val baseUrl = "http://10.0.2.2:3000/api/v1/"

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
        encodeDefaults = true
    }

    override val tokenManager: TokenManager by lazy {
        TokenManager(context)
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(
            jsonConfig.asConverterFactory("application/json".toMediaType())
        )
        .client(klien)
        .build()

    private val retrofitService: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryTernak: RepositoryTernak by lazy {
        JaringanRepositoryTernak(
            serviceApiTernak = retrofitService,
            tokenManager = tokenManager,
            jsonConfig = jsonConfig
        )
    }
}

class AplikasiTernakKU : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}