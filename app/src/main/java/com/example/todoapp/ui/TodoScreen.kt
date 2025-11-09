package com.example.todoapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoapp.viewmodel.TodoViewModel
import com.example.todoapp.viewmodel.TodoFilter

@Composable
fun TodoScreen(vm: TodoViewModel = viewModel()) {
    val todos by vm.filteredTodos.collectAsState()
    val currentFilter by vm.filter.collectAsState()
    var text by rememberSaveable { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        // Input tugas baru
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Tambah tugas...") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (text.isNotBlank()) {
                    vm.addTask(text.trim())
                    text = ""
                }
            },
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Tambah")
        }

        // 🔍 Filter Buttons
        FilterRow(
            selectedFilter = currentFilter,
            onFilterSelected = { vm.setFilter(it) }
        )

        Divider(Modifier.padding(vertical = 8.dp))

        // Daftar Todo
        LazyColumn {
            items(todos) { todo ->
                TodoItem(
                    todo = todo,
                    onToggle = { vm.toggleTask(todo.id) },
                    onDelete = { vm.deleteTask(todo.id) }
                )
            }
        }
    }
}

@Composable
fun FilterRow(selectedFilter: TodoFilter, onFilterSelected: (TodoFilter) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        FilterButton("Semua", selectedFilter == TodoFilter.ALL) { onFilterSelected(TodoFilter.ALL) }
        FilterButton("Aktif", selectedFilter == TodoFilter.ACTIVE) { onFilterSelected(TodoFilter.ACTIVE) }
        FilterButton("Selesai", selectedFilter == TodoFilter.DONE) { onFilterSelected(TodoFilter.DONE) }
    }
}

@Composable
fun FilterButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = if (selected)
            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        else
            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Text(text)
    }
}
