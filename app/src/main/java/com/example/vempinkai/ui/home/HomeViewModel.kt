package com.example.vempinkai.ui.home

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vempinkai.api.StableDiffusionApiService
import com.example.vempinkai.data.models.SdTxt2ImgRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

data class HomeUiState (
    val apiEndpoint: String = "",
    val isLoading: Boolean = false,
    val prompt: String = "",
    val negativePrompt: String = "",
    val generatedImageBitmap: Bitmap? = null,
    val error: String? = null
)

// Encourages SFW, high-quality output
private const val POSITIVE_PROMPT_PREFIX = "masterpiece, best quality, sfw, safe for work,"

// Blocks common NSFW content (append to user's negative prompt)
private const val NEGATIVE_PROMPT_PREFIX = "nsfw, nude, naked, explicit, sex, porn, adult content, lowres, bad anatomy, bad hands, text, watermark, blurry, worst quality, low quality,"

class HomeViewModel(): ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var cachedApi: StableDiffusionApiService? = null
    private var cachedApiEndpoint: String? = null
    private var generationJob: Job? = null

    private fun getOrCreateSdApi(baseUrl: String): StableDiffusionApiService {
        if (cachedApi == null || cachedApiEndpoint != baseUrl) {
            cachedApi = Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(StableDiffusionApiService::class.java)
            cachedApiEndpoint = baseUrl
        }
        return cachedApi!!
    }

    private fun decodeBase64ToBitmap(base64: String): Bitmap? {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    fun updateApiEndpoint(endpointUrl: String) {
        _uiState.value = _uiState.value.copy(apiEndpoint = endpointUrl)
    }

    fun updatePrompt(prompt: String) {
        _uiState.value = _uiState.value.copy(prompt = prompt)
    }

    fun updateNegativePrompt(negativePrompt: String) {
        _uiState.value = _uiState.value.copy(negativePrompt = negativePrompt)
    }

    fun generateImage(prompt: String, negativePrompt: String) {
        generationJob = viewModelScope.launch {
            val baseUrl = _uiState.value.apiEndpoint
            if (baseUrl.isBlank()) {
                _uiState.value = _uiState.value.copy(error = "Please enter API endpoint")
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                generatedImageBitmap = null,
                error = null
            )

            try {
                val api = getOrCreateSdApi(baseUrl)
                val finalPrompt = "$POSITIVE_PROMPT_PREFIX $prompt".trim()
                val finalNegativePrompt = "$NEGATIVE_PROMPT_PREFIX ${negativePrompt}".trim()
                    .takeIf { it.isNotBlank() } ?: NEGATIVE_PROMPT_PREFIX
                val response = api.txt2img(SdTxt2ImgRequest(
                    prompt = finalPrompt,
                    negative_prompt = finalNegativePrompt
                ))

                if (response.isSuccessful) {
                    val base64 = response.body()?.images?.firstOrNull()
                    val bitmap = base64?.let { decodeBase64ToBitmap(it) }
                    Log.d("HomeViewModel", "Generated image: $bitmap")
                    _uiState.value = _uiState.value.copy(generatedImageBitmap = bitmap, error = null)
                } else {
                    val errBody = response.errorBody()?.string()
                    _uiState.value = _uiState.value.copy(error = "Error ${response.code()}: $errBody")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error: ${e.message ?: "Unknown error"}"
                )
            } finally {
                _uiState.value = _uiState.value.copy(
                    isLoading = false
                )
            }
        }
    }

    fun cancelGeneration() {
        viewModelScope.launch {
            try {
                val api = getOrCreateSdApi(_uiState.value.apiEndpoint)
                api.interrupt()
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error during cancellation", e)
            } finally {
                generationJob?.cancel()
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
}