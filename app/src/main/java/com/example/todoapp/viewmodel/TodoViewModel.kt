package com.example.todoapp.viewmodel
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.todoapp.model.Todo
import kotlinx.coroutines.flow.*

enum class TodoFilter { ALL, ACTIVE, DONE }

class TodoViewModel : ViewModel() {
    private val _todos = MutableStateFlow<List<Todo>>(emptyList())
    val todos: StateFlow<List<Todo>> = _todos

    private val _filter = MutableStateFlow(TodoFilter.ALL)
    val filter: StateFlow<TodoFilter> = _filter

    // ✅ Tambahkan query (input pencarian)
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    // ✅ Gabungkan tiga flow: todos, filter, dan query
    val filteredTodos: StateFlow<List<Todo>> = combine(_todos, _filter, _query) { todos, filter, query ->
        todos.filter { todo ->
            val matchFilter = when (filter) {
                TodoFilter.ALL -> true
                TodoFilter.ACTIVE -> !todo.isDone
                TodoFilter.DONE -> todo.isDone
            }
            val matchQuery = todo.title.contains(query, ignoreCase = true)
            matchFilter && matchQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setFilter(filter: TodoFilter) {
        _filter.value = filter
    }

    // ✅ Setter untuk query pencarian
    fun setQuery(query: String) {
        _query.value = query
    }

    fun addTask(title: String) {
        val nextId = (_todos.value.maxOfOrNull { it.id } ?: 0) + 1
        val newTask = Todo(id = nextId, title = title)
        _todos.value = _todos.value + newTask
    }
    fun toggleTask(id: Int) {
        _todos.value = _todos.value.map { t ->
            if (t.id == id) t.copy(isDone = !t.isDone) else t
        }
    }
    fun deleteTask(id: Int) {
        _todos.value = _todos.value.filterNot { it.id == id }
    }

    // ✅ Hitung jumlah tugas aktif & selesai
    fun countActive(): Int = _todos.value.count { !it.isDone }
    fun countDone(): Int = _todos.value.count { it.isDone }
}
