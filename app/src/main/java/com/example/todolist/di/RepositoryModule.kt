package com.example.todolist.di

import com.example.todolist.data.repository.TaskRepositoryImpl
import com.example.todolist.data.repository.SubtaskRepositoryImpl
import com.example.todolist.data.repository.TaskListRepositoryImpl
import com.example.todolist.domain.repository.TaskRepository
import com.example.todolist.domain.repository.SubtaskRepository
import com.example.todolist.domain.repository.TaskListRepository
import com.example.todolist.data.local.dao.TaskDao
import com.example.todolist.data.local.dao.SubtaskDao
import com.example.todolist.data.local.dao.TaskListDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideTaskRepository(taskDao: TaskDao): TaskRepository {
        return TaskRepositoryImpl(taskDao)
    }

    @Provides
    @Singleton
    fun provideSubtaskRepository(subtaskDao: SubtaskDao): SubtaskRepository {
        return SubtaskRepositoryImpl(subtaskDao)
    }

    @Provides
    @Singleton
    fun provideTaskListRepository(taskListDao: TaskListDao): TaskListRepository {
        return TaskListRepositoryImpl(taskListDao)
    }
}
