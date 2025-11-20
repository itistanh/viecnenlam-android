package com.example.todolist.domain.usecase.tasklist

import com.example.todolist.domain.model.TaskList
import com.example.todolist.domain.repository.TaskListRepository
import kotlinx.coroutines.flow.Flow

class GetTaskListsUseCase(
    private val repository: TaskListRepository
) {
    operator fun invoke(): Flow<List<TaskList>> {
        return repository.getTaskLists()
    }
}
