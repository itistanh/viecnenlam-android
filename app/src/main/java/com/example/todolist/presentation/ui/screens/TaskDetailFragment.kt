package com.example.todolist.presentation.ui.screens

import android.app.DatePickerDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.R
import com.example.todolist.databinding.FragmentTaskDetailBinding
import com.example.todolist.domain.model.Task
import com.example.todolist.presentation.ui.adapter.SubtaskAdapter
import com.example.todolist.presentation.viewmodel.TaskDetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class TaskDetailFragment : Fragment(R.layout.fragment_task_detail) {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!

    private val args: TaskDetailFragmentArgs by navArgs()
    private val viewModel: TaskDetailViewModel by viewModels()

    private var currentTask: Task? = null
    private lateinit var subtaskAdapter: SubtaskAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTaskDetailBinding.bind(view)

        setupSubtaskAdapter()
        setupListeners()
        setupEditableFields()
        observeData()

        viewModel.loadTask(args.taskId)
    }

    /** ------------------ KHỞI TẠO ADAPTER ------------------ **/
    private fun setupSubtaskAdapter() {
        subtaskAdapter = SubtaskAdapter(
            mutableListOf(),
            onCheckedChange = { subtask, isChecked ->
                val updated = subtask.copy(isCompleted = isChecked)
                viewModel.updateSubtask(updated)
            },
            onLongClick = { subtask ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Xoá nhiệm vụ phụ")
                    .setMessage("Bạn có chắc muốn xóa '${subtask.title}' không?")
                    .setPositiveButton("Xoá") { _, _ -> viewModel.deleteSubtask(subtask) }
                    .setNegativeButton("Huỷ", null)
                    .show()
            },
            onClick = { subtask ->
                Toast.makeText(requireContext(), "Tính năng xem chi tiết: ${subtask.title} đang bảo trì !", Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { subtask ->
                viewModel.deleteSubtask(subtask)
                Toast.makeText(requireContext(), "Nhiệm vụ phụ:${subtask.title} đã xoá thành công !", Toast.LENGTH_SHORT).show()
            },
            showDeleteButton = true
        )

        binding.recyclerViewSubtasks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = subtaskAdapter
        }
    }

    /** ------------------ QUAN SÁT DỮ LIỆU ------------------ **/
    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.taskDetail.collectLatest { task ->
                task?.let {
                    currentTask = it
                    bindTask(it)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.subtasks.collectLatest { subtasks ->
                subtaskAdapter.updateList(subtasks)
            }
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            val currentTitle = binding.etTaskTitle.text.toString().trim()
            if (currentTitle.isBlank()) {

                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Tên công việc trống")
                    .setMessage("Tên công việc không được để trống. Vui lòng nhập tên công việc trước khi quay lại.")
                    .setPositiveButton("OK", null)
                    .show()


            } else {

                findNavController().popBackStack()
            }

        }

        binding.btnDelete.setOnClickListener {
            currentTask?.let { task ->
                val subtaskCount = viewModel.subtasks.value.count()
                val message = if (subtaskCount > 0) {
                    "Công việc '${task.title}' có $subtaskCount nhiệm vụ phụ.\n\n" +
                            "Nếu xoá công việc này, tất cả các nhiệm vụ phụ cũng sẽ bị xoá.\n\n" +
                            "Bạn có chắc muốn xoá không?"
                } else {
                    "Bạn có chắc muốn xoá '${task.title}' không?"
                }


                val dialog = MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Xoá công việc")
                    .setMessage(message)
                    .setPositiveButton("Xoá") { _, _ ->
                        viewModel.deleteTask(task)
                        findNavController().popBackStack()
                        Toast.makeText(
                            requireContext(),
                            "Đã xoá công việc: '${task.title}' cùng $subtaskCount nhiệm vụ phụ",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .setNegativeButton("Huỷ", null)
                    .create()

                dialog.window?.setBackgroundDrawableResource(R.drawable.dialog_background_inset)

                dialog.show()
            }
        }

        binding.btnImportant.setOnClickListener {
            currentTask?.let { task ->
                val updated = task.copy(isImportant = !task.isImportant)
                viewModel.updateTask(updated)
                updateImportantIcon(updated.isImportant)
                currentTask = updated
            }
        }

        binding.btnComplete.setOnClickListener {
            currentTask?.let { task ->
                val updated = task.copy(isCompleted = !task.isCompleted)
                viewModel.updateTask(updated)
                bindTask(updated)
                currentTask = updated
            }
        }

        binding.btnAddSubtask.setOnClickListener {
            currentTask?.let { task ->
                val input = EditText(requireContext()).apply {
                    hint = "Nhập tiêu đề nhiệm vụ phụ mới"
                    setPadding(40, 30, 40, 30)
                }

                AlertDialog.Builder(requireContext())
                    .setTitle("Thêm nhiệm vụ phụ mới")
                    .setView(input)
                    .setPositiveButton("Thêm") { dialog, _ ->
                        val title = input.text.toString().trim()
                        if (title.isNotEmpty()) {
                            viewModel.addSubtask(task.id, title)
                            Toast.makeText(
                                requireContext(),
                                "Đã thêm nhiệm vụ phụ: $title",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                requireContext(),
                                "Tên nhiệm vụ phụ không được để trống",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        dialog.dismiss()
                    }
                    .setNegativeButton("Huỷ", null)
                    .show()
            }
        }

        binding.btnPickDate.setOnClickListener {
            showDatePicker()
        }
    }

    /** ------------------ CHO PHÉP SỬA TRỰC TIẾP ------------------ **/
    private fun setupEditableFields() {
        binding.etTaskTitle.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val newTitle = binding.etTaskTitle.text.toString().trim()
                currentTask?.let { task ->
                    if (newTitle.isNotEmpty() && newTitle != task.title) {
                        val updated = task.copy(title = newTitle)
                        viewModel.updateTask(updated)
                        currentTask = updated
                    }
                }
            }
        }

        binding.etTaskDescription.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val newDesc = binding.etTaskDescription.text.toString().trim()
                currentTask?.let { task ->
                    if (newDesc != task.description) {
                        val updated = task.copy(description = newDesc)
                        viewModel.updateTask(updated)
                        currentTask = updated
                    }
                }
            }
        }
    }

    /** ------------------ CHỌN NGÀY HẠN ------------------ **/
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        currentTask?.dueAt?.let { calendar.timeInMillis = it }

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                val selectedDate = Calendar.getInstance().apply {
                    set(year, month, day, 0, 0)
                }.timeInMillis

                currentTask?.let { task ->
                    val updated = task.copy(dueAt = selectedDate)
                    viewModel.updateTask(updated)
                    bindTask(updated)
                    currentTask = updated
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    /** ------------------ HIỂN THỊ DỮ LIỆU ------------------ **/
    private fun bindTask(task: Task) = with(binding) {
        etTaskTitle.setText(task.title)
        etTaskDescription.setText(task.description ?: "")
        tvTaskDueDate.text = task.dueAt?.let {
            "Hạn hoàn thành: " + SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it))
        } ?: "Chưa có hạn hoàn thành!"

        updateImportantIcon(task.isImportant)
        btnComplete.text = if (task.isCompleted) "Đánh dấu là chưa hoàn thành" else "Đánh dấu là hoàn thành"
    }

    private fun updateImportantIcon(isImportant: Boolean) {
        val iconRes = if (isImportant) R.drawable.ic_star_filled else R.drawable.ic_star
        binding.btnImportant.setImageResource(iconRes)
        val tintColor = if (isImportant)
            ContextCompat.getColor(requireContext(), R.color.yellow)
        else
            ContextCompat.getColor(requireContext(), android.R.color.black)
        binding.btnImportant.setColorFilter(tintColor)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}
