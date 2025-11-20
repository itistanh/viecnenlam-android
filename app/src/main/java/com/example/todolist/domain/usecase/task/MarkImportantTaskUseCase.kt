package com.example.todolist.domain.usecase.task

import com.example.todolist.domain.repository.TaskRepository

class MarkImportantTaskUseCase(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(taskId: Long, isImportant: Boolean) {
        repository.markImportant(taskId, isImportant)
    }
}
