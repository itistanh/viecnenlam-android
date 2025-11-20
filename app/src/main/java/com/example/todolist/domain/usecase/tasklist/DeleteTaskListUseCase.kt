package com.example.todolist.domain.usecase.tasklist

import com.example.todolist.domain.repository.TaskListRepository

class DeleteTaskListUseCase(
    private val repository: TaskListRepository
) {
    suspend operator fun invoke(taskListId: Long) {
        repository.deleteTaskList(taskListId)
    }
}
