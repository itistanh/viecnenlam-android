package com.example.todolist.domain.usecase.subtask

import com.example.todolist.domain.model.Subtask
import com.example.todolist.domain.model.Task
import javax.inject.Inject

class SubtaskToTaskUseCase @Inject constructor() {

    operator fun invoke(
        subtask: Subtask, listId: Long,
        markCompleted: Boolean = false
    ): Task {
        return Task(
            id = 0L,
            listId = listId,
            title = subtask.title,
            description = subtask.description,
            dueAt = null,
            priority = 0,
            isCompleted = markCompleted,
            isImportant = subtask.isImportant,
            orderIndex = subtask.orderIndex
        )
    }
}
