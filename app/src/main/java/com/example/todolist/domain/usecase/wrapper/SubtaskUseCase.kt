package com.example.todolist.domain.usecase.wrapper

import com.example.todolist.domain.usecase.subtask.*
import com.example.todolist.domain.usecase.task.GetAllTasksUseCase

data class SubtaskUseCases(
    val getSubtasksByTask: GetSubtasksByTaskUseCase,
    val getSubtaskById: GetSubtaskByIdUseCase,
    val createSubtask: CreateSubtaskUseCase,
    val updateSubtask: UpdateSubtaskUseCase,
    val deleteSubtask: DeleteSubtaskUseCase,
    val completeSubtask: CompleteSubtaskUseCase,
    val markImportantSubtask: MarkImportantSubtaskUseCase,
    val subtaskToTask: SubtaskToTaskUseCase,
    val getSubtasksByTaskOnce: GetSubtasksByTaskOnceUseCase,
    val deleteSubtasksByTask: DeleteSubtasksByTaskUseCase,
    val getAllSubtasks: GetAllSubtasksUseCase
)
