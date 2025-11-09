

package com.example.todoapp.ui
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoapp.viewmodel.TodoViewModel
import com.example.todoapp.viewmodel.TodoFilter
import androidx.compose.ui.Alignment

@Composable
fun TodoScreen(vm: TodoViewModel = viewModel()) {
    val todos by vm.filteredTodos.collectAsState()
    val filter by vm.filter.collectAsState()
    val query by vm.query.collectAsState()
    var text by rememberSaveable { mutableStateOf("") }
    var isSearching by rememberSaveable { mutableStateOf(false) }

    // 🔍 hasil pencarian (langsung filter dari semua todo)
    val searchResults = remember(todos, query) {
        todos.filter { it.title.contains(query, ignoreCase = true) }
    }

    Column(Modifier.padding(16.dp)) {
        // 🟢 Tambah tugas baru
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
            modifier = Modifier
                .padding(vertical = 8.dp)
                .fillMaxWidth()
        ) {
            Text("Tambah")
        }

        // 🟢 Pencarian dengan tombol Search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically

        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { vm.setQuery(it) },
                label = { Text("Cari tugas...") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    isSearching = query.isNotBlank()
                },
                modifier = Modifier.height(56.dp)
            ) {
                Text(if (!isSearching) "Search" else "Kembali")
            }
        }

        // 🟢 Mode pencarian aktif
        if (isSearching) {
            Text(
                text = "Hasil pencarian untuk: \"$query\"",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Divider(Modifier.padding(vertical = 8.dp))

            if (searchResults.isEmpty()) {
                Text(
                    text = "Tidak ada hasil ditemukan.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                LazyColumn {
                    items(searchResults) { todo ->
                        TodoItem(
                            todo = todo,
                            onToggle = { vm.toggleTask(todo.id) },
                            onDelete = { vm.deleteTask(todo.id) }
                        )
                    }
                }
            }
        } else {
            // 🟢 Mode normal → tampilkan counter + filter + daftar biasa
            Text(
                text = "Aktif: ${vm.countActive()} | Selesai: ${vm.countDone()}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterButton("Semua", filter == TodoFilter.ALL) { vm.setFilter(TodoFilter.ALL) }
                FilterButton("Aktif", filter == TodoFilter.ACTIVE) { vm.setFilter(TodoFilter.ACTIVE) }
                FilterButton("Selesai", filter == TodoFilter.DONE) { vm.setFilter(TodoFilter.DONE) }
            }

            Divider(Modifier.padding(vertical = 8.dp))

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

        // 🔙 Tombol untuk keluar dari mode search
        if (isSearching) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    isSearching = false
                    vm.setQuery("") // reset pencarian
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Kembali ke daftar")
            }
        }
    }
}

@Composable
fun RowScope.FilterButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .weight(1f)
            .height(40.dp)
    ) {
        Text(label)
    }
}
