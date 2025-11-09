package com.example.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.TodoRepositoryImpl
import com.example.todoapp.model.Todo
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TodoViewModelWithRepo(
    private val repo: TodoRepositoryImpl
) : ViewModel() {

    val todos: StateFlow<List<Todo>> =
        repo.allTodos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTask(title: String) = viewModelScope.launch {
        if (title.isNotBlank()) repo.insert(title)
    }

    fun toggleTask(todo: Todo) = viewModelScope.launch {
        repo.toggle(todo)
    }

    fun deleteTask(todo: Todo) = viewModelScope.launch {
        repo.delete(todo)
    }
}
