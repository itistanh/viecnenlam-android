package com.example.todolist.domain.usecase.task

import com.example.todolist.domain.repository.TaskRepository

class CompleteTaskUseCase(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(taskId: Long, isCompleted: Boolean) {
        repository.completeTask(taskId, isCompleted)
    }
}
