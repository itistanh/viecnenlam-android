package com.example.todolist.data.mappers

import com.example.todolist.data.local.entity.TaskEntity
import com.example.todolist.domain.model.Task

fun TaskEntity.toDomain(): Task {
    return Task(
        id = id,
        listId = listId,
        title = title,
        description = description,
        dueAt = dueAt,
        priority = priority,
        isCompleted = isCompleted,
        isImportant = isImportant,
        orderIndex = orderIndex
    )
}

fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        listId = listId,
        title = title,
        description = description,
        dueAt = dueAt,
        priority = priority,
        isCompleted = isCompleted,
        isImportant = isImportant,
        orderIndex = orderIndex
    )
}
