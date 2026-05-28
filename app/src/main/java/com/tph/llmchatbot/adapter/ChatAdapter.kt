package com.tph.llmchatbot.adapter

import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tph.llmchatbot.R
import com.tph.llmchatbot.databinding.ItemMessageBinding
import com.tph.llmchatbot.model.ChatMessage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatAdapter(
    private val messages: MutableList<ChatMessage>
) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    class ChatViewHolder(val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ItemMessageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ChatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = messages[position]

        holder.binding.messageTextView.text = message.text
        holder.binding.timeTextView.text = formatTime(message.timestamp)

        val rowParams = holder.binding.messageRow.layoutParams as RecyclerView.LayoutParams
        rowParams.width = ViewGroup.LayoutParams.MATCH_PARENT
        holder.binding.messageRow.layoutParams = rowParams

        holder.binding.messageRow.gravity = if (message.isUser) {
            Gravity.END
        } else {
            Gravity.START
        }

        holder.binding.messageBubble.setBackgroundResource(
            if (message.isUser) R.drawable.bg_user_bubble else R.drawable.bg_bot_bubble
        )
    }

    override fun getItemCount(): Int {
        return messages.size
    }

    fun setMessages(newMessages: List<ChatMessage>) {
        messages.clear()
        messages.addAll(newMessages)
        notifyDataSetChanged()
    }

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    private fun formatTime(timestamp: Long): String {
        val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return formatter.format(Date(timestamp))
    }
}