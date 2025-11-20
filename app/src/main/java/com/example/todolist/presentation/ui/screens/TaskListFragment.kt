package com.example.todolist.presentation.ui.screens

import android.app.DatePickerDialog
import android.content.ClipData
import android.os.Bundle
import android.view.DragEvent
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.view.children
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.R
import com.example.todolist.databinding.FragmentTaskListBinding
import com.example.todolist.domain.model.TaskList
import com.example.todolist.domain.usecase.task.SortTaskUseCase
import com.example.todolist.presentation.ui.adapter.SubtaskAdapter
import com.example.todolist.presentation.ui.adapter.TaskAdapter
import com.example.todolist.presentation.ui.adapter.TaskListAdapter
import com.example.todolist.presentation.viewmodel.TaskListViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout


@AndroidEntryPoint
class TaskListFragment : Fragment(R.layout.fragment_task_list) {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TaskListViewModel by viewModels()

    private lateinit var uncompletedAdapter: TaskAdapter
    private lateinit var completedAdapter: TaskAdapter
    private lateinit var taskListAdapter: TaskListAdapter


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTaskListBinding.bind(view)
        setupTaskAdapters()
        setupTaskListsRecycler()
        setupDragAndDrop()
        setupListeners()
        setupSearchBar()
        observeTasks()
        observeTaskLists()
    }

    private fun setupTaskAdapters() {
        uncompletedAdapter = createTaskAdapter()
        completedAdapter = createTaskAdapter()

        uncompletedAdapter.setHasStableIds(true)
        completedAdapter.setHasStableIds(true)

        binding.rvUncompletedTasks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = uncompletedAdapter
        }

        binding.rvCompletedTasks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = completedAdapter
        }

    }

    private fun createTaskAdapter(): TaskAdapter {
        return TaskAdapter(
            onTaskClicked = { task ->
                val action =
                    TaskListFragmentDirections.actionTaskListFragmentToTaskDetailFragment(task.id)
                findNavController().navigate(action)
            },
            onCompleteClick = { taskId, isChecked ->
                viewModel.updateTaskCompletion(taskId, isChecked)
            },
            onImportantClick = { taskId, isImportant ->
                viewModel.updateTaskImportance(taskId, isImportant)
            },
            onSubtaskImportantClick = { subtaskId, isImportant ->
                viewModel.updateSubtaskImportance(subtaskId, isImportant)
            },
            onSubtaskCheckedChange = { subtaskId, isChecked ->
                viewModel.updateSubtaskCompletion(subtaskId, isChecked)
            },

            )
    }

    private fun observeTasks() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.filteredTasks.collectLatest { tasks ->
                val incomplete = tasks.filter { !it.task.isCompleted }
                val complete = tasks.filter { it.task.isCompleted }

                if (uncompletedAdapter.currentList != incomplete) {
                    uncompletedAdapter.submitList(incomplete)
                }
                if (completedAdapter.currentList != complete) {
                    completedAdapter.submitList(complete)
                }

                binding.tvCompletedHeader.visibility =
                    if (complete.isEmpty()) View.GONE else View.VISIBLE
                binding.textEmpty.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }


    private fun setupTaskListsRecycler() {
        taskListAdapter = TaskListAdapter(
            lists = emptyList(),
            onSelectList = { list -> viewModel.setCurrentListId(list.id) },
            onEditList = { list -> showEditListDialog(list) },
            onDeleteList = { list -> viewModel.deleteTaskList(list.id) },
            onAddNewList = { showAddListDialog() },
            defaultListId = 1L
        )
        binding.recyclerViewTaskLists.apply {
            layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = taskListAdapter        }
    }

    private fun observeTaskLists() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.taskLists.collect { lists ->
                taskListAdapter.submitList(lists)
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.currentListId.collect { listId ->
                taskListAdapter.setSelectedList(listId)
            }
        }
    }

    private fun setupListeners() {
        binding.fabAddTask.setOnClickListener { showAddTaskDialog() }
        binding.btnSort.setOnClickListener { view ->
            showSortMenu(view)
        }
        binding.account.setOnClickListener {
            val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("Giới thiệu về chúng tôi")
                .setMessage("Chào mừng bạn đến với Việc Nên Làm!\n\nĐây là ứng dụng quản lý công việc đơn giản được xây dựng theo mô hình MVVM và kiến trúc Clean Architecture.\n\nPhát triển bởi: Phạm Thế Anh\n\nVersion:0.6")
                .setPositiveButton("Tuyệt vời!", null)
                .setIcon(R.mipmap.ic_launcher)
                .create()


            dialog.window?.setBackgroundDrawableResource(R.drawable.bg_search_box)

            dialog.show()
        }

    }


    private fun showSortMenu(anchor: View) {
        val popup = PopupMenu(requireContext(), anchor)
        popup.menuInflater.inflate(R.menu.menu_sort, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.sort_due_date -> viewModel.setSortType(SortTaskUseCase.SortType.DUE_DATE)
                R.id.sort_priority -> viewModel.setSortType(SortTaskUseCase.SortType.PRIORITY)
                R.id.sort_completed -> viewModel.setSortType(SortTaskUseCase.SortType.ORDER_INDEX)
                R.id.sort_title -> viewModel.setSortType(SortTaskUseCase.SortType.TITLE)
            }
            true
        }
        popup.show()
    }


    private fun showAddTaskDialog() {

        val bottomSheetDialog = BottomSheetDialog(requireContext())


        val dialogView = layoutInflater.inflate(R.layout.bottom_sheet_add_task, null)


        bottomSheetDialog.setContentView(dialogView)


        val editTitle = dialogView.findViewById<EditText>(R.id.editTaskTitle)
        val editDescription = dialogView.findViewById<EditText>(R.id.editTaskDescription)
        val btnToggleDescription = dialogView.findViewById<ImageButton>(R.id.btnToggleDescription)
        val btnToggleImportant = dialogView.findViewById<ImageButton>(R.id.btnToggleImportant)
        val btnPickDate = dialogView.findViewById<ImageButton>(R.id.btnPickDate)


        val layoutDescription = dialogView.findViewById<TextInputLayout>(R.id.layoutTaskDescription)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)
        val btnAddTask = dialogView.findViewById<MaterialButton>(R.id.btnAddTask)


        var isImportant = false
        var dueAt: Long? = null

        btnToggleDescription.setOnClickListener {
            layoutDescription.visibility =
                if (layoutDescription.visibility == View.GONE) View.VISIBLE else View.GONE
        }

        btnToggleImportant.setOnClickListener {
            isImportant = !isImportant
            btnToggleImportant.setImageResource(
                if (isImportant) R.drawable.ic_star_filled else R.drawable.ic_star
            )
        }

        btnPickDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    calendar.set(year, month, day, 23, 59, 59)
                    dueAt = calendar.timeInMillis
                    val formatted =
                        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(calendar.time)
                    Toast.makeText(
                        requireContext(), "Hạn hoàn thành: $formatted", Toast.LENGTH_SHORT
                    ).show()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }




        btnAddTask.setOnClickListener {
            val title = editTitle.text.toString().trim()
            val desc = editDescription.text.toString().trim().ifEmpty { null }

            if (title.isNotEmpty()) {
                viewModel.addTask(title, desc, isImportant, dueAt)
                bottomSheetDialog.dismiss()
            } else {

                editTitle.error = "Vui lòng nhập tên công việc"
            }
        }


        btnCancel.setOnClickListener {
            bottomSheetDialog.dismiss()
        }


        bottomSheetDialog.show()
    }

private fun showAddListDialog() {
    val input = EditText(requireContext()).apply { hint = "Tên danh sách" }

    val dialog = AlertDialog.Builder(requireContext())
        .setTitle("Thêm danh sách mới")
        .setView(input)
        .setPositiveButton("Thêm", null)
        .setNegativeButton("Hủy", null)
        .create()

    dialog.setOnShowListener {
        val button = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        button.setOnClickListener {
            val name = input.text.toString().trim()
            if (name.isEmpty()) {
                input.error = "Vui lòng nhập tên danh sách"
            } else {
                viewModel.addTaskList(name)
                dialog.dismiss()
                Toast.makeText(requireContext(), "Đã thêm danh sách mới", Toast.LENGTH_SHORT).show()
            }
        }
    }

    dialog.show()
}


    private fun showEditListDialog(list: TaskList) {
        val input = EditText(requireContext()).apply { setText(list.name) }
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Đổi tên danh sách")
            .setView(input)
            .setPositiveButton("Lưu", null)
            .setNegativeButton("Hủy", null)
            .create()

        dialog.setOnShowListener {
            val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            saveButton.isEnabled = input.text.isNotBlank()

            input.addTextChangedListener {
                saveButton.isEnabled = it?.isNotBlank() == true
            }

            saveButton.setOnClickListener {
                val newName = input.text.toString().trim()
                viewModel.renameTaskList(list, newName)
                dialog.dismiss()
            }
        }

        dialog.show()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupDragAndDrop() {

        uncompletedAdapter.setOnTaskDragStart { task, view ->
            val sortType = viewModel.sortType.value
            if (sortType != SortTaskUseCase.SortType.ORDER_INDEX) {
                Toast.makeText(
                    requireContext(),
                    "Chỉ có thể sắp xếp trong chế độ 'Trình tự của tôi'",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnTaskDragStart
            }

            val data = ClipData.newPlainText("task_id", task.id.toString())
            val shadow = View.DragShadowBuilder(view)
            view.startDragAndDrop(data, shadow, task, 0)
        }

        binding.rvUncompletedTasks.setOnDragListener { _, event ->
            when (event.action) {
                DragEvent.ACTION_DRAG_STARTED -> true


                DragEvent.ACTION_DROP -> {
                    val sortType = viewModel.sortType.value
                    if (sortType != SortTaskUseCase.SortType.ORDER_INDEX) {
                        Toast.makeText(
                            requireContext(),
                            "Chỉ có thể sắp xếp trong chế độ 'Trình tự của tôi'",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnDragListener true
                    }

                    val local = event.localState
                    val y = event.y
                    val rv = binding.rvUncompletedTasks

                    when (local) {
                        is com.example.todolist.domain.model.Task -> {
                            if (local.isCompleted) {
                                Toast.makeText(
                                    requireContext(),
                                    "Không thể di chuyển công việc đã hoàn thành !",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@setOnDragListener true
                            }
                            handleTaskDropInOrderMode(local, y, rv)
                            true
                        }

                        is com.example.todolist.domain.model.Subtask -> {
                            if (local.isCompleted) {
                                Toast.makeText(
                                    requireContext(),
                                    "Không thể di chuyển công việc đã hoàn thành !",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@setOnDragListener true
                            }
                            handleSubtaskDropInOrderMode(local, y, rv)
                            true
                        }

                        else -> false
                    }
                }

                else -> false
            }
        }
    }


    private fun handleTaskDropInOrderMode(
        draggedTask: com.example.todolist.domain.model.Task, y: Float, rv: RecyclerView
    ) {
        var targetTask: com.example.todolist.domain.model.Task? = null


        for (i in 0 until rv.childCount) {
            val child = rv.getChildAt(i)
            val top = child.top.toFloat()
            val bottom = child.bottom.toFloat()
            if (y in top..bottom) {
                val pos = rv.getChildAdapterPosition(child)
                if (pos != RecyclerView.NO_POSITION) {
                    targetTask = uncompletedAdapter.getTaskAt(pos)
                }
                break
            }
        }


        if (targetTask == null || targetTask.id == draggedTask.id) {
            lifecycleScope.launch {
                viewModel.reorderTask(draggedTask.id, newPosition = computeNewPosition(y, rv))
            }
            return
        }


        val hasSubtasks =
            viewModel.taskWithSubtasks.value.any { it.task.id == targetTask.id && it.subtasks.isNotEmpty() }

        if (hasSubtasks) {
            lifecycleScope.launch {
                viewModel.convertTaskToSubtask(draggedTask.id, targetTask.id)
                Toast.makeText(
                    requireContext(),
                    "Chuyển đổi thành nhiệm vụ phụ của công việc :${targetTask.title} thành công!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            lifecycleScope.launch {
                viewModel.reorderTaskRelative(draggedTask.id, targetTask.id)
            }
        }

    }

    private fun handleSubtaskDropInOrderMode(
        subtask: com.example.todolist.domain.model.Subtask, y: Float, rv: RecyclerView
    ) {

        val parentTaskId = subtask.parentTaskId
        if (parentTaskId == null) {

            Toast.makeText(
                requireContext(), "Không xác định được công việc của nhiệm vụ !", Toast.LENGTH_SHORT
            ).show()
            return
        }


        val parentView = rv.parent as? ViewGroup
        val recyclerBounds = IntArray(2).apply { rv.getLocationOnScreen(this) }
        val recyclerTop = recyclerBounds[1]
        val recyclerBottom = recyclerTop + rv.height

        val isOutsideParent = y < recyclerTop - 50 || y > recyclerBottom + 50

        if (isOutsideParent) {
            lifecycleScope.launch {
                viewModel.convertSubtaskToTask(subtask.id, viewModel.currentListId.value)
                Toast.makeText(
                    requireContext(),
                    "Chuyển đổi nhiệm vụ phụ:${subtask.title} thành công việc hoàn tất!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {

            val newPosition = computeNewPosition(y, rv)
            lifecycleScope.launch {
                viewModel.reorderSubtask(
                    subtaskId = subtask.id, newPosition = newPosition, parentTaskId = parentTaskId
                )
            }
        }
    }

    /** -------- TÍNH VỊ TRÍ MỚI (giữa các item) -------- **/
    private fun computeNewPosition(y: Float, rv: RecyclerView): Int {
        var newIndex = rv.childCount
        for (i in 0 until rv.childCount) {
            val child = rv.getChildAt(i)
            if (y < child.bottom) {
                newIndex = i
                break
            }
        }
        return newIndex
    }

    private fun setupSubtaskDragOut(rvSubtasks: RecyclerView, parentTaskId: Long) {
        rvSubtasks.setOnDragListener { _, event ->
            when (event.action) {
                DragEvent.ACTION_DRAG_STARTED -> true
                DragEvent.ACTION_DROP -> {
                    val sortType = viewModel.sortType.value
                    if (sortType != SortTaskUseCase.SortType.ORDER_INDEX) {
                        Toast.makeText(
                            requireContext(),
                            "Chỉ có thể sắp xếp trong chế độ 'Trình tự của tôi'",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnDragListener true
                    }

                    val local = event.localState
                    if (local is com.example.todolist.domain.model.Subtask) {
                        val y = event.y
                        val height = rvSubtasks.height
                        if (y < 0f || y > height.toFloat()) {
                            lifecycleScope.launch {
                                viewModel.convertSubtaskToTask(
                                    local.id, viewModel.currentListId.value
                                )
                                Toast.makeText(
                                    requireContext(),
                                    "Đã chuyển thành Task độc lập",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            lifecycleScope.launch {
                                viewModel.reorderSubtask(
                                    local.id, computeNewPosition(y, rvSubtasks), parentTaskId
                                )
                            }
                        }
                        true
                    } else false
                }

                else -> false
            }
        }
    }

    private fun setupSearchBar() {
        binding.edtSearchTask.addTextChangedListener { text ->
            viewModel.setSearchQuery(text.toString().trim())
        }
    }

}