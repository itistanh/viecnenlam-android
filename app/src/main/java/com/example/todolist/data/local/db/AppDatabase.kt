package com.example.todolist.data.local.db

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.todolist.data.local.dao.TaskDao
import com.example.todolist.data.local.dao.SubtaskDao
import com.example.todolist.data.local.dao.TaskListDao
import com.example.todolist.data.local.entity.TaskEntity
import com.example.todolist.data.local.entity.SubtaskEntity
import com.example.todolist.data.local.entity.TaskListEntity

@Database(
    entities = [TaskEntity::class, SubtaskEntity::class, TaskListEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun subtaskDao(): SubtaskDao
    abstract fun taskListDao(): TaskListDao
}
