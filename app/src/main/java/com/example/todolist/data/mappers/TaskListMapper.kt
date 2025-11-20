package com.example.todolist.data.mapper

import com.example.todolist.data.local.entity.TaskListEntity
import com.example.todolist.domain.model.TaskList

fun TaskListEntity.toDomain(): TaskList {
    return TaskList(
        id = id, name = name, colorHex = colorHex
    )
}

fun TaskList.toEntity(): TaskListEntity {
    return TaskListEntity(
        id = id, name = name, colorHex = colorHex
    )
}
