package com.example.todolist.domain.usecase.wrapper

import com.example.todolist.domain.usecase.task.CompleteTaskUseCase
import com.example.todolist.domain.usecase.task.CreateTaskUseCase
import com.example.todolist.domain.usecase.task.DeleteTaskUseCase
import com.example.todolist.domain.usecase.task.FilterTaskUseCase
import com.example.todolist.domain.usecase.task.GetAllTasksUseCase
import com.example.todolist.domain.usecase.task.GetTaskByIdUseCase
import com.example.todolist.domain.usecase.task.GetTasksByListUseCase
import com.example.todolist.domain.usecase.task.MarkImportantTaskUseCase
import com.example.todolist.domain.usecase.task.SearchTasksUseCase
import com.example.todolist.domain.usecase.task.SortTaskUseCase
import com.example.todolist.domain.usecase.task.TaskToSubtaskUseCase
import com.example.todolist.domain.usecase.task.UpdateTaskOrderUseCase
import com.example.todolist.domain.usecase.task.UpdateTaskUseCase

data class TaskUseCases(
    val getTaskById: GetTaskByIdUseCase,
    val getTasksByList: GetTasksByListUseCase,
    val searchTasks: SearchTasksUseCase,
    val createTask: CreateTaskUseCase,
    val updateTask: UpdateTaskUseCase,
    val deleteTask: DeleteTaskUseCase,
    val completeTask: CompleteTaskUseCase,
    val markImportant: MarkImportantTaskUseCase,
    val sortTask: SortTaskUseCase,
    val filterTask: FilterTaskUseCase,
    val taskToSubtask: TaskToSubtaskUseCase,
    val getAllTasks: GetAllTasksUseCase,
    val updateTaskOrder: UpdateTaskOrderUseCase
)
