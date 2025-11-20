package com.example.todolist.data.repository

import com.example.todolist.data.local.dao.TaskListDao
import com.example.todolist.data.mapper.toDomain
import com.example.todolist.data.mapper.toEntity
import com.example.todolist.domain.model.TaskList
import com.example.todolist.domain.repository.TaskListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskListRepositoryImpl(
    private val taskListDao: TaskListDao
) : TaskListRepository {

    override fun getTaskLists(): Flow<List<TaskList>> {
        return taskListDao.getTaskLists().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun createTaskList(taskList: TaskList): Long {
        return taskListDao.insertTaskList(taskList.toEntity())
    }

    override suspend fun updateTaskList(taskList: TaskList) {
        taskListDao.updateTaskList(taskList.toEntity())
    }

    override suspend fun deleteTaskList(taskListId: Long) {
        taskListDao.deleteTaskList(taskListId)
    }

}
