package com.example.todolist.domain.usecase.task

import com.example.todolist.domain.model.Task
import javax.inject.Inject

class SortTaskUseCase @Inject constructor() {

    enum class SortType {
        DUE_DATE,
        PRIORITY,
        ORDER_INDEX,
        TITLE
    }

    operator fun invoke(tasks: List<Task>, sortType: SortType, ascending: Boolean = true): List<Task> {
        val sorted = when (sortType) {
            SortType.DUE_DATE -> tasks.sortedBy { it.dueAt ?: Long.MAX_VALUE }
            SortType.PRIORITY -> tasks.sortedByDescending { it.isImportant }
            SortType.ORDER_INDEX -> tasks.sortedBy { it.orderIndex }
            SortType.TITLE -> tasks.sortedBy { it.title.lowercase() }
        }
        return if (ascending) sorted else sorted.reversed()
    }
}
