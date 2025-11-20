package com.example.todolist.domain.usecase.task

import com.example.todolist.domain.model.Task
import com.example.todolist.domain.repository.TaskRepository

class UpdateTaskOrderUseCase(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(tasks: List<Task>) {
        tasks.forEach { repository.updateTask(it) }
    }
}
