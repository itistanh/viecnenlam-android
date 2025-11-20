package com.example.todolist.data.repository

import com.example.todolist.data.local.dao.SubtaskDao
import com.example.todolist.data.mapper.toDomain
import com.example.todolist.data.mapper.toEntity
import com.example.todolist.domain.model.Subtask
import com.example.todolist.domain.repository.SubtaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SubtaskRepositoryImpl(
    private val dao: SubtaskDao
) : SubtaskRepository {

    override fun getAllSubtasks(): Flow<List<Subtask>> =
        dao.getAllSubtasks().map { list -> list.map { it.toDomain() } }

    override fun getSubtasksByTask(taskId: Long): Flow<List<Subtask>> =
        dao.getSubtasksByParentId(taskId).map { list -> list.map { it.toDomain() } }

    override suspend fun getSubtaskById(subtaskId: Long): Subtask? =
        dao.getSubtaskById(subtaskId)?.toDomain()

    override suspend fun createSubtask(subtask: Subtask): Long {
        return dao.insertSubtask(subtask.toEntity())
    }

    override suspend fun updateSubtask(subtask: Subtask) = dao.updateSubtask(subtask.toEntity())

    override suspend fun deleteSubtask(subtaskId: Long) = dao.deleteSubtask(subtaskId)

    override suspend fun completeSubtask(subtaskId: Long, isCompleted: Boolean) =
        dao.completeSubtask(subtaskId, isCompleted)

    override suspend fun markImportant(subtaskId: Long, isImportant: Boolean) =
        dao.markImportant(subtaskId, isImportant)

    override suspend fun getSubtasksByTaskOnce(taskId: Long): List<Subtask> =
        dao.getSubtasksByTaskOnce(taskId).map { it.toDomain() }

    override suspend fun deleteSubtasksByTask(taskId: Long) = dao.deleteSubtasksByTask(taskId)
}
