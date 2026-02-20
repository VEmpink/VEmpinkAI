package com.example.vempinkai.services

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.vempinkai.BuildConfig

object SDApiService {
    private const val BASE_URL = "http://localhost:7860/sdapi/v1/"

    val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                // Adjust the token as needed. THIS IS ONLY FOR TESTING PURPOSES
                .addHeader("Authorization", "Bearer ${BuildConfig.CIVITAI_API_TOKEN}")
                .build()
            chain.proceed(request)
        }
        .build()

    val local: SDApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SDApiService::class.java)
    }
}