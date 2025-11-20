package com.example.todolist.di

import com.example.todolist.domain.repository.TaskRepository
import com.example.todolist.domain.repository.SubtaskRepository
import com.example.todolist.domain.repository.TaskListRepository
import com.example.todolist.domain.usecase.task.*
import com.example.todolist.domain.usecase.subtask.*
import com.example.todolist.domain.usecase.tasklist.*
import com.example.todolist.domain.usecase.wrapper.SubtaskUseCases
import com.example.todolist.domain.usecase.wrapper.TaskListUseCases
import com.example.todolist.domain.usecase.wrapper.TaskUseCases
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    // ========================= TASK =========================
    @Provides
    @Singleton
    fun provideTaskUseCases(repository: TaskRepository): TaskUseCases {
        return TaskUseCases(
            getTaskById = GetTaskByIdUseCase(repository),
            getTasksByList = GetTasksByListUseCase(repository),
            searchTasks = SearchTasksUseCase(repository),
            createTask = CreateTaskUseCase(repository),
            updateTask = UpdateTaskUseCase(repository),
            deleteTask = DeleteTaskUseCase(repository),
            completeTask = CompleteTaskUseCase(repository),
            markImportant = MarkImportantTaskUseCase(repository),
            sortTask = SortTaskUseCase(),
            filterTask = FilterTaskUseCase(),
            taskToSubtask = TaskToSubtaskUseCase(),
            getAllTasks = GetAllTasksUseCase(repository),
            updateTaskOrder = UpdateTaskOrderUseCase(repository)
        )
    }

    // ========================= SUBTASK =========================
    @Provides
    @Singleton
    fun provideSubtaskUseCases(repository: SubtaskRepository): SubtaskUseCases {
        return SubtaskUseCases(
            getSubtasksByTask = GetSubtasksByTaskUseCase(repository),
            getSubtaskById = GetSubtaskByIdUseCase(repository),
            createSubtask = CreateSubtaskUseCase(repository),
            updateSubtask = UpdateSubtaskUseCase(repository),
            deleteSubtask = DeleteSubtaskUseCase(repository),
            completeSubtask = CompleteSubtaskUseCase(repository),
            markImportantSubtask = MarkImportantSubtaskUseCase(repository),
            subtaskToTask = SubtaskToTaskUseCase(),
            getSubtasksByTaskOnce = GetSubtasksByTaskOnceUseCase(repository),
            deleteSubtasksByTask = DeleteSubtasksByTaskUseCase(repository),
            getAllSubtasks = GetAllSubtasksUseCase(repository),

            )
    }

    // ========================= TASK LIST =========================
    @Provides
    @Singleton
    fun provideTaskListUseCases(repository: TaskListRepository): TaskListUseCases {
        return TaskListUseCases(
            getTaskLists = GetTaskListsUseCase(repository),
            createTaskList = CreateTaskListUseCase(repository),
            updateTaskList = UpdateTaskListUseCase(repository),
            deleteTaskList = DeleteTaskListUseCase(repository)
        )
    }
}
