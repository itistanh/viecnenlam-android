package com.example.todolist.domain.model

data class TaskWithSubtasks(
    val task: Task, val subtasks: List<Subtask> = emptyList()
)
