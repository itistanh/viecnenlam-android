package com.example.todolist.domain.usecase.subtask

import com.example.todolist.domain.repository.SubtaskRepository

class MarkImportantSubtaskUseCase(
    private val repository: SubtaskRepository
) {
    suspend operator fun invoke(subtaskId: Long, isImportant: Boolean) {
        repository.markImportant(subtaskId, isImportant)
    }
}
