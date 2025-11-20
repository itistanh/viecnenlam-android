package com.example.todolist.data.local.dao

import androidx.room.*
import com.example.todolist.data.local.entity.SubtaskEntity
import com.example.todolist.domain.model.Subtask
import kotlinx.coroutines.flow.Flow

@Dao
interface SubtaskDao {

    @Query("SELECT * FROM subtasks")
    fun getAllSubtasks(): Flow<List<SubtaskEntity>>

    @Query("SELECT * FROM subtasks WHERE parentTaskId = :taskId ORDER BY orderIndex ASC")
    fun getSubtasksByParentId(taskId: Long): Flow<List<SubtaskEntity>>

    @Query("SELECT * FROM subtasks WHERE id = :subtaskId LIMIT 1")
    suspend fun getSubtaskById(subtaskId: Long): SubtaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtask(subtask: SubtaskEntity): Long

    @Update
    suspend fun updateSubtask(subtask: SubtaskEntity)

    @Query("DELETE FROM subtasks WHERE id = :subtaskId")
    suspend fun deleteSubtask(subtaskId: Long)

    @Query("UPDATE subtasks SET isCompleted = :isCompleted WHERE id = :subtaskId")
    suspend fun completeSubtask(subtaskId: Long, isCompleted: Boolean)

    @Query("UPDATE subtasks SET isImportant = :isImportant WHERE id = :subtaskId")
    suspend fun markImportant(subtaskId: Long, isImportant: Boolean)

    @Query("SELECT * FROM subtasks WHERE parentTaskId = :taskId ORDER BY orderIndex ASC")
    suspend fun getSubtasksByTaskOnce(taskId: Long): List<SubtaskEntity>

    @Query("DELETE FROM subtasks WHERE parentTaskId = :taskId")
    suspend fun deleteSubtasksByTask(taskId: Long)

    @Query("SELECT * FROM subtasks WHERE parentTaskId = :taskId")
    fun getSubtasksByTask(taskId: Long): Flow<List<Subtask>>

}
