package com.example.vempinkai.components

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

@Composable
fun ImagePreviewDialog(
    imageSource: ImageSource,
    isGalleryScreen: Boolean = false,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Zoomable Image
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(0.5f, 5f)
                            offset += pan
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = {
                            scale = 1f
                            offset = Offset.Zero
                        })
                    }
                    .graphicsLayer() {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    }
            ) {
                AsyncImage(
                    model = when (imageSource) {
                        is ImageSource.FromBitmap -> imageSource.bitmap
                        is ImageSource.FromFile   -> imageSource.file
                    },
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }

            // Top bar: Back + Save + Download
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Row() {
                    if (!isGalleryScreen) {
                        IconButton(
                            onClick = {
                                try {
                                    when (imageSource) {
                                        is ImageSource.FromBitmap -> {
                                            scope.launch(Dispatchers.IO) {
                                                val dir = File(
                                                    context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                                                    "vempinkai"
                                                )
                                                if (!dir.exists()) dir.mkdirs()
                                                val file = File(
                                                    dir,
                                                    "img_${System.currentTimeMillis()}.png"
                                                )
                                                FileOutputStream(file).use {
                                                    imageSource.bitmap.compress(
                                                        Bitmap.CompressFormat.PNG,
                                                        100,
                                                        it
                                                    )
                                                }
                                                Toast.makeText(
                                                    context,
                                                    "Image saved to ${file.absolutePath}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                        is ImageSource.FromFile -> {
                                            // Do nothing, its already a File!
                                        }
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Failed to save: ${e.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = "Save to app",
                                tint = Color.White
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            val contentValues = ContentValues().apply {
                                put(
                                    MediaStore.Images.Media.DISPLAY_NAME,
                                    "img_${System.currentTimeMillis()}.png"
                                )
                                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                            }
                            val uri = context.contentResolver.insert(
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                contentValues
                            )
                            uri?.let {
                                val bitmap: Bitmap? = when (imageSource) {
                                    is ImageSource.FromBitmap -> imageSource.bitmap
                                    is ImageSource.FromFile ->
                                        BitmapFactory.decodeFile(imageSource.file.absolutePath)
                                }

                                if (bitmap != null) {
                                    context.contentResolver.openOutputStream(it)?.use { outputStream ->
                                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                                    }
                                    Toast.makeText(
                                        context,
                                        "Saved to gallery",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Failed to load image",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                            } ?: run {
                                Toast.makeText(
                                    context,
                                    "Failed to save to gallery",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = "Download to device",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}