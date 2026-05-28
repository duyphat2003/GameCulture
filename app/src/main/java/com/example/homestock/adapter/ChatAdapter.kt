package com.example.homestock.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil // Import quan trọng
import androidx.recyclerview.widget.ListAdapter // Import quan trọng
import androidx.recyclerview.widget.RecyclerView
import com.example.homestock.R
import com.example.homestock.models.ChatMessage

// 1. Thay đổi kế thừa từ RecyclerView.Adapter sang ListAdapter
class ChatAdapter : ListAdapter<ChatMessage, ChatAdapter.ChatViewHolder>(ChatMessageDiffCallback()) {

    // 2. Định nghĩa DiffUtil để ListAdapter biết khi nào cần cập nhật
    class ChatMessageDiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
        override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage) = oldItem === newItem
        override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage) = oldItem == newItem
    }

    override fun getItemViewType(position: Int) = if (getItem(position).isUser) 1 else 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val layout = if (viewType == 1) R.layout.item_message_user else R.layout.item_message_ai
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.itemView.findViewById<TextView>(R.id.tvMessage).text = getItem(position).text
    }

    class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
}