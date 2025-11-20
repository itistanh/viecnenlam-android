package com.example.todolist.domain.repository

import com.example.todolist.domain.model.TaskList
import kotlinx.coroutines.flow.Flow

interface TaskListRepository {
    fun getTaskLists(): Flow<List<TaskList>>
    suspend fun createTaskList(taskList: TaskList): Long
    suspend fun updateTaskList(taskList: TaskList)
    suspend fun deleteTaskList(taskListId: Long)
}