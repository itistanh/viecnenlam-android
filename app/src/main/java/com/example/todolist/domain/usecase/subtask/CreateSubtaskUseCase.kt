package com.example.todolist.domain.usecase.subtask

import com.example.todolist.domain.model.Subtask
import com.example.todolist.domain.repository.SubtaskRepository

class CreateSubtaskUseCase(
    private val repository: SubtaskRepository
) {
    suspend operator fun invoke(subtask: Subtask): Long {
        return repository.createSubtask(subtask)
    }
}
