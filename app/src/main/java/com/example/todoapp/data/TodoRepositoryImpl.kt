package com.example.todoapp.data

import com.example.todoapp.model.Todo
import com.example.todoapp.viewmodel.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class TodoRepositoryImpl(private val dao: TodoDao) : TodoRepository {

    val allTodos: Flow<List<Todo>> = dao.getAllTodos()

    override suspend fun loadAll(): List<Todo> {
        return dao.getAllTodos().firstOrNull() ?: emptyList()
    }

    override suspend fun insert(title: String) {
        dao.insert(Todo(title = title))
    }

    suspend fun toggle(todo: Todo) {
        dao.update(todo.copy(isDone = !todo.isDone))
    }

    suspend fun delete(todo: Todo) {
        dao.delete(todo)
    }
}
