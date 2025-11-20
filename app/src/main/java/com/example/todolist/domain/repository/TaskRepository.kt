package com.example.todolist.domain.repository

import com.example.todolist.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    suspend fun getTaskById(taskId: Long): Task?
    fun getTasksByList(listId: Long): Flow<List<Task>>
    fun searchTasks(listId: Long, query: String): Flow<List<Task>>
    suspend fun createTask(task: Task): Long
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(taskId: Long)
    suspend fun completeTask(taskId: Long, isCompleted: Boolean)
    suspend fun markImportant(taskId: Long, isImportant: Boolean)
    fun getAllTasks(): Flow<List<Task>>


}