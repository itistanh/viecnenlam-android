package com.example.todolist.domain.usecase.wrapper

import com.example.todolist.domain.repository.TaskRepository
import com.example.todolist.domain.repository.SubtaskRepository
import com.example.todolist.domain.usecase.subtask.SubtaskToTaskUseCase
import com.example.todolist.domain.usecase.task.TaskToSubtaskUseCase
import javax.inject.Inject

class MoveTaskOrSubtaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val subtaskRepository: SubtaskRepository,
    private val subtaskToTaskUseCase: SubtaskToTaskUseCase,
    private val taskToSubtaskUseCase: TaskToSubtaskUseCase
) {

    suspend fun moveSubtaskToTask(subtaskId: Long, listId: Long) {
        val subtask = subtaskRepository.getSubtaskById(subtaskId) ?: return
        val newTask = subtaskToTaskUseCase(subtask, listId, subtask.isCompleted)
        taskRepository.createTask(newTask)
        subtaskRepository.deleteSubtask(subtaskId)
    }


    suspend fun moveTaskToSubtask(taskId: Long, parentTaskId: Long) {
        val task = taskRepository.getTaskById(taskId) ?: return
        val newSubtask = taskToSubtaskUseCase(task, parentTaskId)
        subtaskRepository.createSubtask(newSubtask)


        val children = subtaskRepository.getSubtasksByTaskOnce(taskId)
        for (child in children) {
            subtaskRepository.updateSubtask(child.copy(parentTaskId = parentTaskId))
        }

        taskRepository.deleteTask(taskId)
    }
}
