package com.example.todolist.data.mapper

import com.example.todolist.data.local.entity.SubtaskEntity
import com.example.todolist.domain.model.Subtask

fun SubtaskEntity.toDomain() = Subtask(
    id = id,
    parentTaskId = parentTaskId,
    title = title,
    description = description,
    isCompleted = isCompleted,
    isImportant = isImportant,
    orderIndex = orderIndex
)

fun Subtask.toEntity() = SubtaskEntity(
    id = id,
    parentTaskId = parentTaskId,
    title = title,
    description = description,
    isCompleted = isCompleted,
    isImportant = isImportant,
    orderIndex = orderIndex
)
