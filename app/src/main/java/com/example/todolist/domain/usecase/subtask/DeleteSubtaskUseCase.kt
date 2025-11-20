package com.example.todolist.domain.usecase.subtask

import com.example.todolist.domain.repository.SubtaskRepository

class DeleteSubtaskUseCase(
    private val repository: SubtaskRepository
) {
    suspend operator fun invoke(subtaskId: Long) {
        repository.deleteSubtask(subtaskId)
    }
}
