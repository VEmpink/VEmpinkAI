package com.example.vempinkai.api

import com.example.vempinkai.data.models.CivitAiGenerationRequest
import com.example.vempinkai.data.models.CivitAiGenerationResponse
import com.example.vempinkai.data.models.CivitAiModelsResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface CivitAiApiService {
    @GET("/models")
    suspend fun getModels(): Response<CivitAiModelsResponse>
}

interface CivitAiGenerationApiService {
    @POST("/v1/consumer/jobs")
    suspend fun generateImage(
        @Query("wait") wait: Boolean = false,
        @Query("detailed") detailed: Boolean = false,
        @Body postRequest: CivitAiGenerationRequest
    ): Response<CivitAiGenerationResponse>

    @GET("/v1/consumer/jobs")
    suspend fun getJobStatus(
        @Query("token") token: String
    ): Response<CivitAiGenerationResponse>
}