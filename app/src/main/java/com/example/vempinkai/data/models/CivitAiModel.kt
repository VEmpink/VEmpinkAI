package com.example.vempinkai.data.models

import com.google.gson.annotations.SerializedName

data class CivitAiModelsResponse(
    val items: List<CivitAiModel>,
    val metadata: CivitAiMetadata?
)

// Pagination metadata
data class CivitAiMetadata(
    val totalItems: Int?,
    val currentPage: Int?,
    val pageSize: Int?,
    val totalPages: Int?,
    val nextPage: String?,
    val prevPage: String?
)

data class CivitAiModel(
    val id: Int,
    val name: String?,
    val type: String?,
    // ... other fields as needed
)

data class CivitAiGenerationRequest(
    @SerializedName("\$type") val type: String = "textToImage",
    val baseModel: String = "SD_1_5",
    val model: String = "urn:air:sd1:checkpoint:civitai:4201@130072",
    val params: CivitAiGenerationParams
)

data class CivitAiGenerationParams(
    val prompt: String,
    val negativePrompt: String? = null,
    val scheduler: String = "EulerA",
    val steps: Int = 20,
    val cfgScale: Int = 7,
    val width: Int = 512,
    val height: Int = 512,
    val seed: Int = -1,
    val clipSkip: Int = 2
)

data class CivitAiGenerationResponse(
    val token: String,
    val jobs: List<CivitAiJob>
)

data class CivitAiJob(
    val jobId: String,
    val cost: Double?,
    val result: CivitAiJobResult?,
    val scheduled: Boolean
)

data class CivitAiJobResult(
    val blobKey: String?,
    val available: Boolean,
    val blobUrl: String?,
    val blobUrlExpirationDate: String?
)