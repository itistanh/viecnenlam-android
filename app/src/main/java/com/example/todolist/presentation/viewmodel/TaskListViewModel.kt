package com.example.todolist.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.domain.model.Task
import com.example.todolist.domain.model.TaskList
import com.example.todolist.domain.model.TaskWithSubtasks
import com.example.todolist.domain.usecase.subtask.SubtaskToTaskUseCase
import com.example.todolist.domain.usecase.task.SortTaskUseCase
import com.example.todolist.domain.usecase.wrapper.MoveTaskOrSubtaskUseCase
import com.example.todolist.domain.usecase.wrapper.SubtaskUseCases
import com.example.todolist.domain.usecase.wrapper.TaskListUseCases
import com.example.todolist.domain.usecase.wrapper.TaskUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val taskListUseCases: TaskListUseCases,
    private val taskUseCases: TaskUseCases,
    private val subtaskUseCases: SubtaskUseCases,
    private val subtaskToTaskUseCase: SubtaskToTaskUseCase,
    private val moveTaskOrSubtaskUseCase: MoveTaskOrSubtaskUseCase,
    private val sortTaskUseCase: SortTaskUseCase
) : ViewModel() {

    val taskLists: StateFlow<List<TaskList>> =
        taskListUseCases.getTaskLists().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())


    private val _currentListId = MutableStateFlow<Long>(1L)
    val currentListId: StateFlow<Long> = _currentListId


    private val _sortType = MutableStateFlow(SortTaskUseCase.SortType.ORDER_INDEX)
    val sortType: StateFlow<SortTaskUseCase.SortType> = _sortType

    private val _ascending = MutableStateFlow(true)


    val tasks: StateFlow<List<Task>> =
        _currentListId.flatMapLatest { listId -> taskUseCases.getTasksByList(listId) }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())


    val taskWithSubtasks: StateFlow<List<TaskWithSubtasks>> =
        combine(tasks, subtaskUseCases.getAllSubtasks()) { tasksList, subtasks ->
            tasksList.map { task ->
                val relatedSubs = subtasks.filter { it.parentTaskId == task.id }
                TaskWithSubtasks(task, relatedSubs)

            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            val existingLists = taskListUseCases.getTaskLists().first()
            if (existingLists.isEmpty()) {
                val defaultList = TaskList(
                    id = 1L, name = "Danh sách công việc", colorHex = "#3F51B5"
                )
                taskListUseCases.createTaskList(defaultList)
                _currentListId.value = 1L
            }
        }
    }


    fun addTask(
        title: String,
        description: String? = null,
        isImportant: Boolean = false,
        dueAt: Long? = null
    ) {
        viewModelScope.launch {
            val task = Task(
                listId = currentListId.value,
                title = title,
                description = description,
                isImportant = isImportant,
                dueAt = dueAt
            )
            taskUseCases.createTask(task)
        }
    }


    fun setCurrentListId(listId: Long) {
        _currentListId.value = listId
        _searchQuery.value = ""
    }


    private var isUpdating = false

    fun updateTaskCompletion(taskId: Long, isCompleted: Boolean) {
        if (isUpdating) return
        viewModelScope.launch {
            isUpdating = true
            try {
                taskUseCases.completeTask(taskId, isCompleted)
                if (isCompleted) {
                    val subtasks = subtaskUseCases.getSubtasksByTaskOnce(taskId)
                    subtasks.forEach {
                        subtaskUseCases.completeSubtask(it.id, true)
                    }
                    val newTasks = subtasks.map { subtask ->
                        subtaskToTaskUseCase(subtask, currentListId.value, markCompleted = true)
                    }
                    newTasks.forEach { taskUseCases.createTask(it) }
                    subtaskUseCases.deleteSubtasksByTask(taskId)
                }
            } finally {
                delay(200)
                isUpdating = false
            }
        }
    }

    fun updateTaskImportance(taskId: Long, isImportant: Boolean) {
        viewModelScope.launch { taskUseCases.markImportant(taskId, isImportant) }
    }

    fun addTaskList(name: String, colorHex: String? = null) {
        viewModelScope.launch {
            val taskList = TaskList(name = name, colorHex = colorHex)
            taskListUseCases.createTaskList(taskList)
        }
    }

    fun renameTaskList(taskList: TaskList, newName: String) {
        viewModelScope.launch {
            taskListUseCases.updateTaskList(taskList.copy(name = newName))
        }
    }

    fun deleteTaskList(taskListId: Long) {
        if (taskListId == 1L) return
        viewModelScope.launch {
            taskListUseCases.deleteTaskList(taskListId)
            if (currentListId.value == taskListId) {
                _currentListId.value = 1L
            }
        }
    }

    fun updateSubtaskImportance(subtaskId: Long, isImportant: Boolean) {
        viewModelScope.launch {
            subtaskUseCases.markImportantSubtask(subtaskId, isImportant)
        }
    }

    fun updateSubtaskCompletion(subtaskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            val subtask = subtaskUseCases.getSubtaskById(subtaskId)
            if (subtask != null && isCompleted) {
                val parentTaskId = subtask.parentTaskId
                subtaskUseCases.completeSubtask(subtaskId, true)
                val subtasksOfParent = subtaskUseCases.getSubtasksByTaskOnce(parentTaskId)
                val allCompleted = subtasksOfParent.all { it.isCompleted }

                val newTask = subtaskToTaskUseCase(
                    subtask.copy(isCompleted = true), currentListId.value, markCompleted = true
                ).copy(id = 0L)

                taskUseCases.createTask(newTask)
                subtaskUseCases.deleteSubtask(subtaskId)

                if (allCompleted) {
                    taskUseCases.completeTask(parentTaskId, true)
                }

            } else {
                subtaskUseCases.completeSubtask(subtaskId, isCompleted)
            }
        }
    }


    private val _searchQuery = MutableStateFlow("")

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }


    val filteredTasks: StateFlow<List<TaskWithSubtasks>> = combine(
        taskWithSubtasks, _searchQuery, _sortType, _ascending
    ) { allTasks, query, sort, asc ->
        val filtered = if (query.isBlank()) allTasks
        else allTasks.filter {
            it.task.title.contains(query, ignoreCase = true)
        }


        val sorted = sortTaskUseCase(filtered.map { it.task }, sort, asc)
        sorted.map { sortedTask ->
            val subtasks = filtered.find { it.task.id == sortedTask.id }?.subtasks ?: emptyList()
            TaskWithSubtasks(sortedTask, subtasks)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())


    fun setSortType(type: SortTaskUseCase.SortType) {
        _sortType.value = type
    }

    fun reorderTask(taskId: Long, newPosition: Int) {
        viewModelScope.launch {
            val listId = currentListId.value
            val allTasks = taskUseCases.getTasksByList(listId).first().sortedBy { it.orderIndex }

            val task = allTasks.find { it.id == taskId } ?: return@launch
            val reordered = allTasks.toMutableList().apply {
                remove(task)
                add(newPosition.coerceIn(0, size), task)
            }

            reordered.forEachIndexed { index, t ->
                if (t.orderIndex != index) {
                    taskUseCases.updateTask(t.copy(orderIndex = index))
                }
            }
        }
    }

    /**
     * Sắp xếp lại task dựa theo vị trí tương đối với task mục tiêu (target)
     */
    fun reorderTaskRelative(draggedId: Long, targetId: Long) {
        viewModelScope.launch {
            val listId = currentListId.value
            val tasks = taskUseCases.getTasksByList(listId).first().sortedBy { it.orderIndex }
                .toMutableList()

            val dragged = tasks.find { it.id == draggedId } ?: return@launch
            val targetIndex = tasks.indexOfFirst { it.id == targetId }
            if (targetIndex == -1) return@launch

            tasks.remove(dragged)
            tasks.add(targetIndex, dragged)

            tasks.forEachIndexed { index, t ->
                if (t.orderIndex != index) {
                    taskUseCases.updateTask(t.copy(orderIndex = index))
                }
            }
        }
    }

    /**
     * Sắp xếp lại subtask trong cùng task cha
     */
    fun reorderSubtask(subtaskId: Long, newPosition: Int, parentTaskId: Long) {
        viewModelScope.launch {
            val allSubtasks = subtaskUseCases.getAllSubtasks().first()
            val sameParent =
                allSubtasks.filter { it.parentTaskId == parentTaskId }.sortedBy { it.orderIndex }

            val subtask = sameParent.find { it.id == subtaskId } ?: return@launch

            val reordered = sameParent.toMutableList().apply {
                remove(subtask)
                add(newPosition.coerceIn(0, size), subtask)
            }

            reordered.forEachIndexed { index, st ->
                if (st.orderIndex != index) {
                    subtaskUseCases.updateSubtask(st.copy(orderIndex = index))
                }
            }
        }
    }


    /**
     * Chuyển một Task độc lập thành Subtask của task khác
     */
    fun convertTaskToSubtask(taskId: Long, targetTaskId: Long) {
        viewModelScope.launch {
            moveTaskOrSubtaskUseCase.moveTaskToSubtask(taskId, targetTaskId)
        }
    }

    /**
     * Chuyển một Subtask thành Task độc lập
     */
    fun convertSubtaskToTask(subtaskId: Long, listId: Long) {
        viewModelScope.launch {
            moveTaskOrSubtaskUseCase.moveSubtaskToTask(subtaskId, listId)
        }
    }


}
