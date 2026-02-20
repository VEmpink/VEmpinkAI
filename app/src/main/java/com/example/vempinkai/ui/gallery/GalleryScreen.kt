package com.example.vempinkai.ui.gallery

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.vempinkai.components.ImagePreviewDialog
import com.example.vempinkai.components.ImageSource

@Composable
fun GalleryScreen(
    viewModel: GalleryViewModel = viewModel()
) {
    val imageFiles by viewModel.imageFiles.collectAsStateWithLifecycle()
    var showPreview by remember { mutableStateOf(false) }
    var selectedImageIndex by remember { mutableStateOf<Int?>(null) }


    LaunchedEffect(Unit) {
        viewModel.loadSavedImages()
    }

    if (imageFiles.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No saved images yet")
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(imageFiles.size, key = { index -> imageFiles[index].absolutePath }) { index ->
                val file = imageFiles[index]
                AsyncImage(
                    model = file,
                    contentDescription = null,
                    modifier = Modifier
                        .aspectRatio(1f)
                        .border(1.dp, MaterialTheme.colorScheme.outline)
                        .clickable(onClick = {
                            showPreview = true
                            selectedImageIndex = index
                        }),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }

    if (showPreview && imageFiles.isNotEmpty() && selectedImageIndex != null) {
        ImagePreviewDialog(
            imageSource = ImageSource.FromFile(imageFiles[selectedImageIndex!!]),
            isGalleryScreen = true,
            onDismiss = { showPreview = false }
        )
    }
}