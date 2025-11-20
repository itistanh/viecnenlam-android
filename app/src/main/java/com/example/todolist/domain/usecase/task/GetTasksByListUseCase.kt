package com.example.todolist.domain.usecase.task

import com.example.todolist.domain.model.Task
import com.example.todolist.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

class GetTasksByListUseCase(
    private val repository: TaskRepository
) {
    operator fun invoke(listId: Long): Flow<List<Task>> {
        return repository.getTasksByList(listId)
    }
}
