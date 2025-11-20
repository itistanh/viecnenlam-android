package com.example.todolist.domain.usecase.tasklist

import com.example.todolist.domain.model.TaskList
import com.example.todolist.domain.repository.TaskListRepository

class CreateTaskListUseCase(
    private val repository: TaskListRepository
) {
    suspend operator fun invoke(taskList: TaskList): Long {
        return repository.createTaskList(taskList)
    }
}
