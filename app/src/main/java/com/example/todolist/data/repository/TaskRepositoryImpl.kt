package com.example.todolist.data.repository

import com.example.todolist.data.local.dao.TaskDao
import com.example.todolist.data.mappers.toDomain
import com.example.todolist.data.mappers.toEntity
import com.example.todolist.domain.model.Task
import com.example.todolist.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(
    private val taskDao: TaskDao
) : TaskRepository {

    override suspend fun getTaskById(taskId: Long): Task? {
        return taskDao.getTaskById(taskId)?.toDomain()
    }

    override fun getTasksByList(listId: Long): Flow<List<Task>> {
        return taskDao.getTasksByList(listId).map { list -> list.map { it.toDomain() } }
    }

    override fun searchTasks(listId: Long, query: String): Flow<List<Task>> {
        return taskDao.searchTasks(listId, query).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun createTask(task: Task): Long {
        return taskDao.insertTask(task.toEntity())
    }

    override suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.toEntity())
    }

    override suspend fun deleteTask(taskId: Long) {
        taskDao.deleteTask(taskId)
    }

    override suspend fun completeTask(taskId: Long, isCompleted: Boolean) {
        taskDao.completeTask(taskId, isCompleted)
    }


    override suspend fun markImportant(taskId: Long, isImportant: Boolean) {
        taskDao.markImportant(taskId, isImportant)
    }

    override fun getAllTasks(): Flow<List<Task>> {
        return taskDao.getAllTasks().map { list -> list.map { it.toDomain() } }
    }
}
