package com.example.todolist.domain.usecase.subtask

import com.example.todolist.domain.model.Subtask
import com.example.todolist.domain.repository.SubtaskRepository

class GetSubtasksByTaskOnceUseCase(
    private val repository: SubtaskRepository
) {
    suspend operator fun invoke(taskId: Long): List<Subtask> {
        return repository.getSubtasksByTaskOnce(taskId)
    }
}
