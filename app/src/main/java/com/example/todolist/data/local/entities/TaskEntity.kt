package com.example.todolist.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,

    @ColumnInfo(name = "list_id") val listId: Long = 1L,

    @ColumnInfo(name = "title") val title: String,

    @ColumnInfo(name = "description") val description: String? = null,

    @ColumnInfo(name = "due_at") val dueAt: Long? = null, // epoch millis

    @ColumnInfo(name = "priority") val priority: Int = 0,

    @ColumnInfo(name = "is_completed") val isCompleted: Boolean = false,

    @ColumnInfo(name = "is_important") val isImportant: Boolean = false,

    @ColumnInfo(name = "order_index") val orderIndex: Int = 0
)
