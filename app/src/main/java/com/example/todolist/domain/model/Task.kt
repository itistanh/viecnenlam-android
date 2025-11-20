package com.example.todolist.domain.model

data class Task(
    val id: Long = 0L,
    val listId: Long,
    val title: String,
    val description: String? = null,
    val dueAt: Long? = null,
    val priority: Int = 0,
    val isCompleted: Boolean = false,
    val isImportant: Boolean = false,
    val orderIndex: Int = 0
)
