package com.example.todolist.domain.usecase.subtask

import com.example.todolist.domain.repository.SubtaskRepository

class CompleteSubtaskUseCase(
    private val repository: SubtaskRepository
) {
    suspend operator fun invoke(subtaskId: Long, isCompleted: Boolean) {
        repository.completeSubtask(subtaskId, isCompleted)
    }
}
