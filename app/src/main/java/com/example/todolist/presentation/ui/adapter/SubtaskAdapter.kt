package com.example.todolist.presentation.ui.adapter

import android.content.ClipData
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.R
import com.example.todolist.domain.model.Subtask
import java.util.Collections

class SubtaskAdapter(
    private val subtasks: MutableList<Subtask>,
    private val onCheckedChange: ((subtask: Subtask, isChecked: Boolean) -> Unit)? = null,
    private val onLongClick: ((subtask: Subtask) -> Unit)? = null,
    private val onClick: ((subtask: Subtask) -> Unit)? = null,
    private val onImportantClick: ((subtask: Subtask) -> Unit)? = null,
    private val onDeleteClick: ((subtask: Subtask) -> Unit)? = null,
    private val showDeleteButton: Boolean = false,
    private val isEditable: Boolean = true,
    private val showImportantIcon: Boolean = true,
    private val onSubtaskDragStart: ((Subtask, View) -> Unit)? = null

) : RecyclerView.Adapter<SubtaskAdapter.SubtaskViewHolder>() {


    inner class SubtaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cbCompleted: CheckBox = view.findViewById(R.id.cbSubtaskCompleted)
        val tvTitle: TextView = view.findViewById(R.id.tvSubtaskTitle)
        val ivImportant: ImageView = view.findViewById(R.id.ivSubtaskImportant)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeleteSubtask)

        private var currentSubtask: Subtask? = null

        fun bind(subtask: Subtask) {
            currentSubtask = subtask

            tvTitle.text = subtask.title
            cbCompleted.isChecked = subtask.isCompleted


            tvTitle.paintFlags =
                if (subtask.isCompleted) tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                else tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()


            cbCompleted.isEnabled = isEditable
            cbCompleted.setOnCheckedChangeListener(null)
            if (isEditable) {
                cbCompleted.setOnCheckedChangeListener { _, checked ->
                    onCheckedChange?.invoke(subtask, checked)
                }
            }


            if (showDeleteButton) {
                btnDelete.visibility = View.VISIBLE
                ivImportant.visibility = View.GONE
                btnDelete.setOnClickListener { onDeleteClick?.invoke(subtask) }
            } else {
                btnDelete.visibility = View.GONE
                if (showImportantIcon) {
                    ivImportant.visibility = View.VISIBLE
                    ivImportant.setImageResource(
                        if (subtask.isImportant) R.drawable.ic_star_filled else R.drawable.ic_star
                    )
                    ivImportant.setOnClickListener {
                        if (isEditable) onImportantClick?.invoke(subtask)
                    }
                } else {
                    ivImportant.visibility = View.GONE
                    ivImportant.setOnClickListener(null)
                }
            }


            itemView.setOnClickListener {
                if (isEditable) onClick?.invoke(subtask)
            }
            itemView.setOnLongClickListener {
                if (isEditable) {
                    onLongClick?.invoke(subtask)
                    true
                } else false
            }
            itemView.setOnLongClickListener {
                onSubtaskDragStart?.invoke(subtask, itemView)
                true
            }
            itemView.setOnLongClickListener {
                val data = ClipData.newPlainText("subtask_id", subtask.id.toString())
                val shadow = View.DragShadowBuilder(itemView)
                itemView.startDragAndDrop(data, shadow, null, 0)
                true
            }

            itemView.setOnLongClickListener {
                val shadow = View.DragShadowBuilder(itemView)

                itemView.startDragAndDrop(
                    ClipData.newPlainText("subtask", subtask.id.toString()), shadow, subtask, 0
                )
                true
            }


        }


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubtaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_subtask, parent, false)
        return SubtaskViewHolder(view)
    }

    override fun getItemCount() = subtasks.size

    override fun onBindViewHolder(holder: SubtaskViewHolder, position: Int) {
        val subtask = subtasks[position]
        holder.bind(subtask)
    }

    fun updateList(newSubtasks: List<Subtask>) {
        subtasks.clear()
        subtasks.addAll(newSubtasks)
        notifyDataSetChanged()
    }


}
