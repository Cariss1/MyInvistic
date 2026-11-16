package com.example.myinvistic

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class ChatAdapter(
    private val messages: MutableList<ChatMessage>,
    var characterAvatarRes: Int = R.drawable.childe_anim
) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val layoutChilde: LinearLayout = itemView.findViewById(R.id.layoutChildeMessage)
        val tvChildeText: TextView = itemView.findViewById(R.id.tvChildeText)
        val tvChildeTime: TextView = itemView.findViewById(R.id.tvChildeTime)
        val ivChildeAvatar: ImageView = itemView.findViewById(R.id.ivChildeAvatar)

        val layoutUser: LinearLayout = itemView.findViewById(R.id.layoutUserMessage)
        val tvUserText: TextView = itemView.findViewById(R.id.tvUserText)
        val tvUserTime: TextView = itemView.findViewById(R.id.tvUserTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = messages[position]

        if (message.isUser) {
            holder.layoutUser.visibility = View.VISIBLE
            holder.layoutChilde.visibility = View.GONE
            holder.tvUserText.text = message.text
            holder.tvUserTime.text = message.time
        } else {
            holder.layoutChilde.visibility = View.VISIBLE
            holder.layoutUser.visibility = View.GONE
            holder.tvChildeText.text = message.text
            holder.tvChildeTime.text = message.time

            Glide.with(holder.itemView.context)
                .load(characterAvatarRes)
                .into(holder.ivChildeAvatar)
        }
    }

    override fun getItemCount(): Int = messages.size

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }
}
