package com.example.todolist.domain.usecase.task

import com.example.todolist.domain.model.Task
import java.util.*

class FilterTaskUseCase {

    enum class FilterType {
        COMPLETED,
        IMPORTANT,
        OVERDUE,
        ACTIVE
    }

    operator fun invoke(tasks: List<Task>, filterType: FilterType): List<Task> {
        val now = System.currentTimeMillis()
        return when (filterType) {
            FilterType.COMPLETED -> tasks.filter { it.isCompleted }
            FilterType.IMPORTANT -> tasks.filter { it.isImportant }
            FilterType.OVERDUE -> tasks.filter { (it.dueAt ?: Long.MAX_VALUE) < now && !it.isCompleted }
            FilterType.ACTIVE -> tasks.filter { !it.isCompleted }
        }
    }
}
