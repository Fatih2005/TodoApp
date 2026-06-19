package com.flokin.todoapp.model

data class Todo(
    val id: String = "",
    val title: String = "",
    val priority: String = "low",
    val done: Boolean = false
)