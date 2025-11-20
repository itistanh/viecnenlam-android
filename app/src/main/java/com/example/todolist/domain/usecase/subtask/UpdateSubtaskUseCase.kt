package com.example.todolist.domain.usecase.subtask

import com.example.todolist.domain.model.Subtask
import com.example.todolist.domain.repository.SubtaskRepository

class UpdateSubtaskUseCase(
    private val repository: SubtaskRepository
) {
    suspend operator fun invoke(subtask: Subtask) {
        repository.updateSubtask(subtask)
    }
}
