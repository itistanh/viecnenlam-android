package com.example.todolist.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.domain.model.Subtask
import com.example.todolist.domain.model.Task
import com.example.todolist.domain.usecase.wrapper.SubtaskUseCases
import com.example.todolist.domain.usecase.wrapper.TaskUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val taskUseCases: TaskUseCases,
    private val subtaskUseCases: SubtaskUseCases
) : ViewModel() {

    private val _taskDetail = MutableStateFlow<Task?>(null)
    val taskDetail: StateFlow<Task?> = _taskDetail

    private val _subtasks = MutableStateFlow<List<Subtask>>(emptyList())
    val subtasks: StateFlow<List<Subtask>> = _subtasks

    fun loadTask(taskId: Long) {
        viewModelScope.launch {
            _taskDetail.value = taskUseCases.getTaskById(taskId)
            subtaskUseCases.getSubtasksByTask(taskId).collect {
                _subtasks.value = it
            }
        }
    }

    fun addSubtask(taskId: Long, title: String) {
        viewModelScope.launch {
            val subtask = Subtask(parentTaskId = taskId, title = title)
            subtaskUseCases.createSubtask(subtask)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskUseCases.deleteTask(task.id)
        }
    }


    fun updateTask(task: Task) {
        viewModelScope.launch { taskUseCases.updateTask(task) }
    }

    fun deleteSubtask(subtask: Subtask) {
        viewModelScope.launch { subtaskUseCases.deleteSubtask(subtask.id) }
    }


    fun updateSubtask(updated: Subtask) {
        viewModelScope.launch {

            subtaskUseCases.completeSubtask(updated.id, updated.isCompleted)

            val parentTask = taskUseCases.getTaskById(updated.parentTaskId ?: return@launch)

            if (updated.isCompleted) {

                val newTask = Task(
                    id = 0L,
                    title = updated.title,
                    description = "Hoàn thành từ: ${parentTask?.title ?: "Không rõ"}",
                    isCompleted = true,
                    isImportant = parentTask?.isImportant ?: false,
                    priority = parentTask?.priority ?: 0,
                    orderIndex = parentTask?.orderIndex ?: 0,
                    listId = parentTask?.listId ?: 0,
                    dueAt = System.currentTimeMillis()
                )

                taskUseCases.createTask(newTask)


                subtaskUseCases.deleteSubtask(updated.id)
            }


            parentTask?.let { task ->
                val refreshed = subtaskUseCases.getSubtasksByTaskOnce(task.id)
                _subtasks.value = refreshed

                val allDone = refreshed.isEmpty()
                taskUseCases.completeTask(task.id, allDone)
                _taskDetail.value = _taskDetail.value?.copy(isCompleted = allDone)
            }

        }
    }




}

