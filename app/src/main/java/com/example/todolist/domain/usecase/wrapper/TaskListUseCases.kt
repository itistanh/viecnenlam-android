package com.example.todolist.domain.usecase.wrapper

import com.example.todolist.domain.usecase.tasklist.CreateTaskListUseCase
import com.example.todolist.domain.usecase.tasklist.DeleteTaskListUseCase
import com.example.todolist.domain.usecase.tasklist.GetTaskListsUseCase
import com.example.todolist.domain.usecase.tasklist.UpdateTaskListUseCase

data class TaskListUseCases(
    val getTaskLists: GetTaskListsUseCase,
    val createTaskList: CreateTaskListUseCase,
    val updateTaskList: UpdateTaskListUseCase,
    val deleteTaskList: DeleteTaskListUseCase
)
