package com.example.todolist.domain.repository

import com.example.todolist.domain.model.Subtask
import kotlinx.coroutines.flow.Flow

interface SubtaskRepository {
    fun getAllSubtasks(): Flow<List<Subtask>>
    fun getSubtasksByTask(taskId: Long): Flow<List<Subtask>>
    suspend fun getSubtaskById(subtaskId: Long): Subtask?

    suspend fun createSubtask(subtask: Subtask): Long
    suspend fun updateSubtask(subtask: Subtask)
    suspend fun deleteSubtask(subtaskId: Long)
    suspend fun completeSubtask(subtaskId: Long, isCompleted: Boolean)
    suspend fun markImportant(subtaskId: Long, isImportant: Boolean)
    suspend fun getSubtasksByTaskOnce(taskId: Long): List<Subtask>
    suspend fun deleteSubtasksByTask(taskId: Long)

}

