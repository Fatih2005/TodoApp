package com.flokin.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flokin.todoapp.model.Todo
import com.flokin.todoapp.repository.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn

class TodoViewModel : ViewModel() {
    private val repo = TodoRepository()

    val todos: StateFlow<List<Todo>> = repo.getTodos()
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val _opState = MutableStateFlow<String?>(null)
    val opState: StateFlow<String?> = _opState.asStateFlow()

    fun createTodo(title: String, priority: String = "low") {
        if (title.isBlank()) {
            _opState.value = "Judul todo tidak boleh kosong"
            return
        }
        if (title.length > 200) {
            _opState.value = "Judul terlalu panjang (maksimal 200 karakter)"
            return
        }
        repo.createTodo(title, priority)
    }

    fun toggleDone(todoId: String, done: Boolean) = repo.toggleDone(todoId, done)
    fun updateTitle(todoId: String, title: String) = repo.updateTitle(todoId, title)
    fun deleteTodo(todoId: String) = repo.deleteTodo(todoId)
    fun clearOpState() { _opState.value = null }
}