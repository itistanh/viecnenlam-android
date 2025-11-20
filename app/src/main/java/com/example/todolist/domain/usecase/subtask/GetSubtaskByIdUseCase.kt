package com.example.todolist.domain.usecase.subtask

import com.example.todolist.domain.model.Subtask
import com.example.todolist.domain.repository.SubtaskRepository

class GetSubtaskByIdUseCase(
    private val repository: SubtaskRepository
) {
    suspend operator fun invoke(subtaskId: Long): Subtask? {
        return repository.getSubtaskById(subtaskId)
    }
}
