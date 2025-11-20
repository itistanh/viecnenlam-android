package com.example.todolist.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "subtasks", indices = [Index(value = ["parentTaskId"])])
data class SubtaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val parentTaskId: Long,
    val title: String,
    val description: String? = null,
    val isCompleted: Boolean = false,
    val isImportant: Boolean = false,
    val orderIndex: Int = 0
)
