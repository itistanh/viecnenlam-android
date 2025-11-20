package com.example.todolist.presentation.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.R
import com.example.todolist.domain.model.TaskList

class TaskListAdapter(
    private var lists: List<TaskList>,
    private val onSelectList: (TaskList) -> Unit,
    private val onEditList: (TaskList) -> Unit,
    private val onDeleteList: (TaskList) -> Unit,
    private val onAddNewList: () -> Unit,
    private val defaultListId: Long
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var selectedListId: Long = defaultListId

    companion object {
        private const val TYPE_LIST = 0
        private const val TYPE_ADD_BUTTON = 1
    }

    fun submitList(newList: List<TaskList>) {
        lists = newList
        notifyDataSetChanged()
    }

    fun setSelectedList(listId: Long) {
        if (selectedListId != listId) {
            selectedListId = listId
            notifyDataSetChanged()
        }
    }

    override fun getItemCount(): Int = lists.size + 1

    override fun getItemViewType(position: Int): Int =
        if (position < lists.size) TYPE_LIST else TYPE_ADD_BUTTON

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_LIST) {
            val view = inflater.inflate(R.layout.item_task_list, parent, false)
            TaskListViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_add_list_button, parent, false)
            AddListViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is TaskListViewHolder -> holder.bind(lists[position])
            is AddListViewHolder -> holder.bind()
        }
    }

    inner class TaskListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvListName)

        fun bind(list: TaskList) {
            val context = itemView.context
            val isSelected = list.id == selectedListId

            tvName.text = list.name
            tvName.setBackgroundResource(
                if (isSelected) R.drawable.bg_tasklist_selected else R.drawable.bg_tasklist_normal
            )
            tvName.setTextColor(
                ContextCompat.getColor(
                    context, if (isSelected) R.color.white else R.color.den_dam
                )
            )
            itemView.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) onSelectList(list)
            }


            itemView.setOnLongClickListener {
                val popup = PopupMenu(context, it)
                popup.menuInflater.inflate(R.menu.menu_tasklist_options, popup.menu)
                if (list.id == defaultListId) {
                    popup.menu.findItem(R.id.action_delete).isVisible = false
                }

                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.action_rename -> onEditList(list)
                        R.id.action_delete -> onDeleteList(list)
                    }
                    true
                }
                popup.show()
                true
            }

        }
    }

    inner class AddListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind() {
            itemView.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) onAddNewList()
            }
        }
    }
}
