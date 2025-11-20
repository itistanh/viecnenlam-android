package com.example.todolist.domain.model

data class Subtask(
    val id: Long = 0L,
    val parentTaskId: Long,
    val title: String,
    val description: String? = null,
    val isCompleted: Boolean = false,
    val isImportant: Boolean = false,
    val orderIndex: Int = 0
)