package com.example.todolist.domain.usecase.subtask

import com.example.todolist.domain.repository.SubtaskRepository
import javax.inject.Inject

class DeleteSubtasksByTaskUseCase @Inject constructor(
    private val repository: SubtaskRepository
) {
    suspend operator fun invoke(taskId: Long) {
        repository.deleteSubtasksByTask(taskId)
    }
}
