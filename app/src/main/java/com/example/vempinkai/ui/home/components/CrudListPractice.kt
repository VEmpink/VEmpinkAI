package com.example.vempinkai.ui.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.UUID

data class TodoItem (
    val id: UUID,
    val label: String
)

class TodoViewModel: ViewModel() {
    val todo = mutableStateOf(value = "")
    val todoList = mutableStateListOf<TodoItem>()
}

@Composable
fun CrudListPractice() {
    val viewModel: TodoViewModel = viewModel()
    val todo = viewModel.todo
    val todoList = viewModel.todoList
    val showErrorDialog = remember { mutableStateOf(value = false) }

    Column() {
        Text(
            text = "Level 2 Kotlin Practice - List + key + event",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
        )

        Spacer(modifier = Modifier.height(height = 16.dp))

        LazyColumn() {
            items(items = todoList, key = { todoItem -> todoItem.id }) { todoItem ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "• ")
                    Text(text = todoItem.label)
                    IconButton (
                        onClick = {
                            todoList.remove(element = todoItem)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete Todo",
                            tint = Color.Red
                        )
                    }
                }
            }
        }

        if (todoList.isNotEmpty()) {
            Spacer(modifier = Modifier.height(height = 16.dp))
        }

        TextField(
            value = todo.value,
            onValueChange = { value ->
                todo.value = value
            }
        )

        Button(
            onClick = {
                if (todo.value.isEmpty()) {
                    showErrorDialog.value = true
                }else {
                    todoList.add(
                        TodoItem(id = UUID.randomUUID(), label = todo.value)
                    )
                    // Reset
                    todo.value = ""
                }
            }
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add Todo",
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Text(text = "Add Todo")
        }

        if (showErrorDialog.value) {
            AlertDialog(
                onDismissRequest = {
                    showErrorDialog.value = false  // Close dialog
                },
                title = {
                    Text(text = "Validation Error")
                },
                text = {
                    Text(text = "Require")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showErrorDialog.value = false  // Close dialog
                        }
                    ) {
                        Text(text = "OK")
                    }
                }
            )
        }
    }
}