package com.example.vempinkai.data.models

data class SdTxt2ImgRequest(
    val prompt: String,
    val negative_prompt: String? = null,
    val steps: Int = 20,
    val width: Int = 512,
    val height: Int = 512,
    val cfg_scale: Int = 7,
    val seed: Int = -1
)

data class SdTxt2ImgResponse(
    val images: List<String>,  // base64 PNG
    val parameters: Map<String, Any>?,
    val info: String?
)