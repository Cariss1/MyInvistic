package com.example.myinvistic

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistoryAdapter(private val historyList: List<String>) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val actionText: TextView = view.findViewById(R.id.tvHistoryAction)
        val dateText: TextView = view.findViewById(R.id.tvHistoryDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // Ми будемо зберігати дані у форматі "Біг (+30 XP)|12 Лист, 14:30"
        val parts = historyList[position].split("|")
        holder.actionText.text = parts[0]
        holder.dateText.text = if (parts.size > 1) parts[1] else ""
    }

    override fun getItemCount() = historyList.size
}