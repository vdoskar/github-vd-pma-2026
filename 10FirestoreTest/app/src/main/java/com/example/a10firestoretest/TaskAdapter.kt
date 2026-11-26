package com.example.a10firestoretest

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.a10firestoretest.databinding.ItemTaskBinding

class TaskAdapter(
    private val onChecked: (Task, Boolean) -> Unit,
    private val onDelete: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiff) {
    class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)
        val binding = holder.binding
        binding.textTitle.text = task.title
        binding.textNote.isVisible = task.note.isNotBlank()
        binding.textNote.text = task.note

        binding.checkCompleted.isChecked = task.completed
        binding.checkCompleted.setOnClickListener {
            val checked = binding.checkCompleted.isChecked
            binding.checkCompleted.isChecked = task.completed
            onChecked(task, checked)
        }
        binding.buttonDelete.setOnClickListener { onDelete(task) }
    }

    private object TaskDiff : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Task, newItem: Task) = oldItem == newItem
    }
}
