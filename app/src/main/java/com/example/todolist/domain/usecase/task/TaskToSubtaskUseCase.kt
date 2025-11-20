package com.example.todolist.domain.usecase.task

import com.example.todolist.domain.model.Subtask
import com.example.todolist.domain.model.Task
import javax.inject.Inject

class TaskToSubtaskUseCase @Inject constructor() {

    operator fun invoke(task: Task, parentTaskId: Long): Subtask {
        return Subtask(
            id = 0L,
            parentTaskId = parentTaskId,
            title = task.title,
            description = task.description,
            isCompleted = task.isCompleted,
            isImportant = task.isImportant,
            orderIndex = task.orderIndex
        )
    }

}
