package com.tph.llmchatbot.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long
)