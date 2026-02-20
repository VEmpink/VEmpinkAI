package com.example.vempinkai.ui.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun getColorTextCondition(count: Int): Color = when {
    count >= 10 -> Color.Red
    count >= 5 -> Color.Yellow
    else -> Color.Black
}

@Composable
fun CounterConditionalPractice() {
    var count by remember { mutableIntStateOf(value = 0) }

    Column() {
        Text(
            text = "Level 1 Kotlin Practice - Counter + Conditional UI",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
        )

        Spacer(modifier = Modifier.height(height = 16.dp))

        Text(
            text = "Count $count",
            color = getColorTextCondition(count),
        )

        Button(
            onClick = {
                count++
            },
            enabled = count < 10
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Count",
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
        }
    }
}