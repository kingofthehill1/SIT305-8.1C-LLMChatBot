package com.tph.llmchatbot.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.tph.llmchatbot.model.ChatMessage

@Dao
interface ChatMessageDao {

    @Insert
    suspend fun insertMessage(message: ChatMessage)

    @Query("SELECT * FROM chat_messages WHERE username = :username ORDER BY timestamp ASC")
    suspend fun getMessagesForUser(username: String): List<ChatMessage>

    @Query("DELETE FROM chat_messages WHERE username = :username")
    suspend fun clearMessagesForUser(username: String)
}