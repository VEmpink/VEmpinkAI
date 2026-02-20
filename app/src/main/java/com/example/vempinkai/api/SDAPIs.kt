package com.example.vempinkai.api

import com.example.vempinkai.data.models.SdTxt2ImgRequest
import com.example.vempinkai.data.models.SdTxt2ImgResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface StableDiffusionApiService {
    @POST("/sdapi/v1/txt2img")
    suspend fun txt2img(@Body request: SdTxt2ImgRequest): Response<SdTxt2ImgResponse>

    @POST("/sdapi/v1/interrupt")
    suspend fun interrupt(): Response<Unit>
}