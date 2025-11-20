package com.example.todolist.data.local.dao

import androidx.room.*
import com.example.todolist.data.local.entity.TaskListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskListDao {

    @Query("SELECT * FROM task_lists ORDER BY id ASC")
    fun getTaskLists(): Flow<List<TaskListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaskList(taskList: TaskListEntity): Long

    @Update
    suspend fun updateTaskList(taskList: TaskListEntity)

    @Query("DELETE FROM task_lists WHERE id = :taskListId")
    suspend fun deleteTaskList(taskListId: Long)
}
