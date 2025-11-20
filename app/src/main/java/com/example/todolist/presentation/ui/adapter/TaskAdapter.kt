package com.example.todolist.presentation.ui.adapter

import android.content.ClipData
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.R
import com.example.todolist.domain.model.Task
import com.example.todolist.domain.model.TaskWithSubtasks

class TaskAdapter(
    private val onTaskClicked: (task: Task) -> Unit,
    private val onCompleteClick: (taskId: Long, isChecked: Boolean) -> Unit,
    private val onImportantClick: (taskId: Long, isImportant: Boolean) -> Unit,
    private val onSubtaskImportantClick: (subtaskId: Long, isImportant: Boolean) -> Unit,
    private val onSubtaskCheckedChange: ((subtaskId: Long, isChecked: Boolean) -> Unit)? = null,
    private val isEditable: Boolean = true,
    private var onTaskDragStart: ((Task, View) -> Unit)? = null
) : ListAdapter<TaskWithSubtasks, TaskAdapter.TaskViewHolder>(DiffCallback()) {
    init {
        setHasStableIds(true)
    }


    inner class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cbCompleted: CheckBox = view.findViewById(R.id.cbCompleted)
        val tvTitle: TextView = view.findViewById(R.id.tvTaskTitle)
        val tvDescription: TextView = view.findViewById(R.id.tvTaskDescription)
        val ivImportant: ImageView = view.findViewById(R.id.ivImportant)
        val rvSubtasks: RecyclerView = view.findViewById(R.id.recyclerViewSubtasks)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val (task, subtasks) = getItem(position)
        holder.tvTitle.text = task.title
        holder.tvDescription.text = task.description ?: ""
        holder.cbCompleted.isChecked = task.isCompleted
        holder.ivImportant.setImageResource(
            if (task.isImportant) R.drawable.ic_star_filled else R.drawable.ic_star
        )


        if (task.isCompleted) {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvDescription.paintFlags =
                holder.tvDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            val context = holder.itemView.context
            holder.tvTitle.setTextColor(ContextCompat.getColor(context, R.color.xanh_nhat))
            holder.tvDescription.setTextColor(ContextCompat.getColor(context, R.color.xanh_nhat))
            holder.ivImportant.setColorFilter(ContextCompat.getColor(context, R.color.xanh_nhat))
        } else {
            holder.tvTitle.paintFlags =
                holder.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvDescription.paintFlags =
                holder.tvDescription.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            val context = holder.itemView.context
            holder.tvTitle.setTextColor(ContextCompat.getColor(context, R.color.den_dam))
            holder.tvDescription.setTextColor(ContextCompat.getColor(context, R.color.den_dam))
        }


        holder.cbCompleted.isEnabled = isEditable
        holder.ivImportant.isEnabled = isEditable

        if (isEditable) {
            holder.cbCompleted.setOnCheckedChangeListener { _, checked ->
                onCompleteClick(task.id, checked)
            }
            holder.ivImportant.setOnClickListener {
                onImportantClick(task.id, !task.isImportant)
            }
        } else {
            holder.cbCompleted.setOnCheckedChangeListener(null)
            holder.ivImportant.setOnClickListener(null)
        }


        holder.itemView.setOnClickListener {
            onTaskClicked(task)
        }


        val subtaskAdapter = SubtaskAdapter(
            subtasks.toMutableList(),
            onCheckedChange = { subtask, isChecked ->
                if (isEditable) onSubtaskCheckedChange?.invoke(subtask.id, isChecked)
            },
            onLongClick = {},
            onClick = { subtask ->
                if (isEditable) {
                    Toast.makeText(holder.itemView.context, subtask.title, Toast.LENGTH_SHORT)
                        .show()
                }
            },
            onImportantClick = { subtask ->
                if (isEditable) onSubtaskImportantClick(subtask.id, !subtask.isImportant)
            },
            showDeleteButton = false,
            isEditable = isEditable,
            showImportantIcon = true,
            onSubtaskDragStart = { subtask, view ->
                val data = ClipData.newPlainText("subtask_id", subtask.id.toString())
                val shadow = View.DragShadowBuilder(view)
                view.startDragAndDrop(data, shadow, null, 0)
            }

        )

        holder.rvSubtasks.apply {
            layoutManager = LinearLayoutManager(holder.itemView.context)
            adapter = subtaskAdapter
            isNestedScrollingEnabled = false
        }
        holder.itemView.setOnLongClickListener {
            onTaskDragStart?.invoke(task, holder.itemView)
            true
        }
        holder.itemView.setOnLongClickListener {
            val shadow = View.DragShadowBuilder(holder.itemView)
            holder.itemView.startDragAndDrop(
                ClipData.newPlainText("task", task.id.toString()),
                shadow,
                task,
                0
            )
            true
        }


    }

    class DiffCallback : DiffUtil.ItemCallback<TaskWithSubtasks>() {
        override fun areItemsTheSame(
            oldItem: TaskWithSubtasks,
            newItem: TaskWithSubtasks
        ): Boolean {
            return oldItem.task.id == newItem.task.id
        }

        override fun areContentsTheSame(
            oldItem: TaskWithSubtasks,
            newItem: TaskWithSubtasks
        ): Boolean {
            return oldItem == newItem
        }


    }

    override fun getItemId(position: Int): Long = currentList[position].task.id


    fun getTaskAt(position: Int): Task = currentList[position].task


    fun setOnTaskDragStart(callback: (Task, View) -> Unit): TaskAdapter {
        onTaskDragStart = callback
        return this
    }


}
