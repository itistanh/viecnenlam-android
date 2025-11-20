package com.example.todolist.domain.usecase.task

import com.example.todolist.domain.model.Task
import com.example.todolist.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

class SearchTasksUseCase(
    private val repository: TaskRepository
) {
    operator fun invoke(listId: Long, query: String): Flow<List<Task>> {
        return repository.searchTasks(listId, query)
    }
}
