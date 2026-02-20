package com.example.vempinkai.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vempinkai.components.ImagePreviewDialog
import com.example.vempinkai.components.ImageSource

@Composable
fun HomeScreen() {
    val homeViewModel: HomeViewModel = viewModel()
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    var showPreview by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .fillMaxSize()
    ) {
        OutlinedTextField(
            value = uiState.apiEndpoint,
            onValueChange = { homeViewModel.updateApiEndpoint(it) },
            label = { Text(text = "API Endpoint") },
            placeholder = { Text(text = "http://192.168.1.37:7860/sdapi/v1/") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
                .border(
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    shape = MaterialTheme.shapes.small
                )
                .clickable(enabled = uiState.generatedImageBitmap != null) {
                    showPreview = true
                },
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.generatedImageBitmap != null -> {
                    Image(
                        bitmap = uiState.generatedImageBitmap!!.asImageBitmap(),
                        contentDescription = "Generated Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
                else -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.Photo,
                            contentDescription = "Image Empty",
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = "No image generated yet.",
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.prompt,
            onValueChange = { homeViewModel.updatePrompt(it) },
            label = { Text(text = "Prompt") },
            modifier = Modifier
                .height(96.dp)
                .fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.negativePrompt,
            onValueChange = { homeViewModel.updateNegativePrompt(it) },
            label = { Text(text = "Negative Prompt") },
            modifier = Modifier
                .height(96.dp)
                .fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth(),
            colors = if (uiState.isLoading) ButtonDefaults.buttonColors(
                containerColor = Color.Red,
                contentColor = Color.White
            ) else ButtonDefaults.buttonColors(),
            onClick = {
                if (uiState.isLoading) {
                    homeViewModel.cancelGeneration()
                } else {
                    homeViewModel.generateImage(
                        prompt = uiState.prompt,
                        negativePrompt = uiState.negativePrompt
                    )
                }
            }
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.width(8.dp))
                Text(text = "Cancel", fontSize = MaterialTheme.typography.titleMedium.fontSize)
            } else {
                Icon(
                    modifier = Modifier.size(20.dp),
                    imageVector = Icons.Outlined.Brush,
                    contentDescription = "Brush"
                )
                Spacer(Modifier.width(8.dp))
                Text(text = "Generate", fontSize = MaterialTheme.typography.titleMedium.fontSize)
            }
        }

        if (uiState.error != null) {
            Spacer(modifier = Modifier.height(height = 8.dp))
            Text(
                text = uiState.error!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (showPreview && uiState.generatedImageBitmap != null) {
            ImagePreviewDialog(
                imageSource = ImageSource.FromBitmap(uiState.generatedImageBitmap!!),
                onDismiss = {
                    showPreview = false
                }
            )
        }
    }
}