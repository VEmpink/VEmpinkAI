package com.example.vempinkai.ui.gallery

import android.app.Application
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class GalleryViewModel(application: Application): AndroidViewModel(application) {
    private val context = application.applicationContext
    private val _imageFiles = MutableStateFlow<List<File>>(emptyList())
    val imageFiles: StateFlow<List<File>> = _imageFiles.asStateFlow()

    fun loadSavedImages() {
        viewModelScope.launch(Dispatchers.IO) {
            // Make sure the path matches ImagePreviewDialog.kt
            val dir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                "vempinkai"
            )
            val files = dir.listFiles()
                ?.filter { it.extension.equals("png", ignoreCase = true) }
                ?.sortedByDescending { it.lastModified() }
                ?: emptyList()
            _imageFiles.value = files
        }
    }
}