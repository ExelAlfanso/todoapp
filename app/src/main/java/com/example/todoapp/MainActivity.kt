package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoapp.data.TodoDatabase
import com.example.todoapp.data.TodoRepositoryImpl
import com.example.todoapp.ui.TodoScreen
import com.example.todoapp.viewmodel.TodoViewModelFactory
import com.example.todoapp.viewmodel.TodoViewModelWithRepo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = TodoDatabase.getDatabase(applicationContext)
        val repo = TodoRepositoryImpl(db.todoDao())
        val factory = TodoViewModelFactory(repo)

        setContent {
            val vm: TodoViewModelWithRepo = viewModel(factory = factory)
            TodoScreen(vm)
        }
    }
}
