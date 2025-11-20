package com.example.todolist.domain.model

data class TaskList(
    val id: Long = 0L, val name: String, val colorHex: String? = null
)
