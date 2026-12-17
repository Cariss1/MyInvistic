package com.example.myinvistic

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TasksAdapter(
    private val tasks: MutableList<QuestTask>,
    private val onTaskClick: (QuestTask) -> Unit,
    private val onTaskDelete: (QuestTask) -> Unit
) : RecyclerView.Adapter<TasksAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rootLayout: View = itemView.findViewById(R.id.llTaskItemRoot)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val tvAiReason: TextView = itemView.findViewById(R.id.tvTaskAiReason)
        val tvXp: TextView = itemView.findViewById(R.id.tvTaskXp)
        val ibDelete: ImageButton = itemView.findViewById(R.id.ibDeleteTask)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.tvTitle.text = task.title
        holder.tvXp.text = "+${task.xp} XP"

        if (!task.aiReason.isNullOrEmpty()) {
            holder.tvAiReason.visibility = View.VISIBLE
            holder.tvAiReason.text = "💬 ${task.aiReason}"
        } else {
            holder.tvAiReason.visibility = View.GONE
        }

        if (task.isCustom) {
            holder.ibDelete.visibility = View.VISIBLE
            holder.ibDelete.setOnClickListener {
                onTaskDelete(task)
            }
        } else {
            holder.ibDelete.visibility = View.GONE
        }

        holder.rootLayout.setOnClickListener {
            holder.rootLayout.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(90)
                .withEndAction {
                    holder.rootLayout.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(120)
                        .start()
                    onTaskClick(task)
                }
                .start()
        }
    }

    override fun getItemCount(): Int = tasks.size

    fun addTask(task: QuestTask) {
        tasks.add(0, task)
        notifyItemInserted(0)
    }

    fun removeTask(task: QuestTask) {
        val index = tasks.indexOf(task)
        if (index != -1) {
            tasks.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}
