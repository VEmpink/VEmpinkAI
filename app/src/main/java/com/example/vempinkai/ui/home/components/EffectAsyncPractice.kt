package com.example.vempinkai.ui.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

sealed class FetchingState {
    data object Loading : FetchingState()
    data object Success : FetchingState()
    data object Error : FetchingState()
}

@Composable
fun DummyTestFetchSection(label: String, delayFetch: Long, successText: String, asError: Boolean = false) {
    val fetchState = remember { mutableStateOf<FetchingState>(value = FetchingState.Loading) }

    LaunchedEffect(key1 = Unit) {
        delay(timeMillis = delayFetch)
        if (asError) {
            fetchState.value = FetchingState.Error
        } else {
            fetchState.value = FetchingState.Success
        }
    }

    when (fetchState.value) {
        is FetchingState.Loading -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(size = 20.dp), strokeWidth = 1.dp)
                Text(text = "Fetching $label...")
            }
        }
        is FetchingState.Error -> {
            Text(text = "Error fetching data $label", color = Color.Red)
        }
        // is Success
        else -> {
            Text(text = successText)
        }
    }
}

@Composable
fun EffectAsyncPractice() {
    Column() {
        Text(
            text = "Level 3 Kotlin Practice - Effect + Async",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
        )

        Spacer(modifier = Modifier.height(height = 16.dp))

        DummyTestFetchSection(label = "Foos", delayFetch = 2000, successText = "Burger")
        DummyTestFetchSection(label = "Drinks", delayFetch = 1000, successText = "Beer", asError = true)
    }
}