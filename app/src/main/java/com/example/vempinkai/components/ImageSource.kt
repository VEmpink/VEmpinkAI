package com.example.vempinkai.components

import android.graphics.Bitmap
import java.io.File

sealed class ImageSource {
    data class FromBitmap(val bitmap: Bitmap) : ImageSource()
    data class FromFile(val file: File) : ImageSource()
}