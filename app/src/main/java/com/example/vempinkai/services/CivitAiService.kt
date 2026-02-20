package com.example.vempinkai.services

import com.example.vempinkai.api.CivitAiApiService
import com.example.vempinkai.api.CivitAiGenerationApiService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.vempinkai.BuildConfig

object CivitAiInstance {
    private const val BASE_URL = "https://civitai.com/api/v1/"
    private const val IMG_GENERATION_BASE_URL = "https://orchestration.civitai.com/"

    val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer ${BuildConfig.CIVITAI_API_TOKEN}")
                .build()
            chain.proceed(request)
        }
        .build()

    val api: CivitAiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CivitAiApiService::class.java)
    }

    val apiGenerateImage: CivitAiGenerationApiService by lazy {
        Retrofit.Builder()
            .baseUrl(IMG_GENERATION_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CivitAiGenerationApiService::class.java)
    }
}