package com.example.todolist.data.local.dao

import androidx.room.*
import com.example.todolist.data.local.entity.TaskEntity
import com.example.todolist.domain.model.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE list_id = :listId ORDER BY order_index ASC")
    fun getTasksByList(listId: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE list_id = :listId AND title LIKE '%' || :query || '%' ORDER BY order_index ASC")
    fun searchTasks(listId: Long, query: String): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: Long)

    @Query("UPDATE tasks SET is_completed = :isCompleted WHERE id = :taskId")
    suspend fun completeTask(taskId: Long, isCompleted: Boolean)

    @Query("UPDATE tasks SET is_important = :isImportant WHERE id = :taskId")
    suspend fun markImportant(taskId: Long, isImportant: Boolean)

    @Query("SELECT * FROM tasks ORDER BY order_index ASC")
    fun getAllTasks(): Flow<List<TaskEntity>>

}
