package com.example.todolist.domain.usecase.subtask

import com.example.todolist.domain.model.Subtask
import com.example.todolist.domain.repository.SubtaskRepository
import kotlinx.coroutines.flow.Flow

class GetAllSubtasksUseCase(
    private val repository: SubtaskRepository
) {
    operator fun invoke(): Flow<List<Subtask>> {
        return repository.getAllSubtasks()
    }
}
