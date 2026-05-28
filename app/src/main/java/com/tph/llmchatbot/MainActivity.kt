package com.tph.llmchatbot

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.tph.llmchatbot.adapter.ChatAdapter
import com.tph.llmchatbot.data.ChatDatabase
import com.tph.llmchatbot.databinding.ActivityMainBinding
import com.tph.llmchatbot.model.ChatMessage
import com.tph.llmchatbot.repository.GeminiRepository
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var database: ChatDatabase

    private val geminiRepository = GeminiRepository()
    private val messages = mutableListOf<ChatMessage>()

    private var username = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = ChatDatabase.getDatabase(this)

        setupRecyclerView()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(messages)

        binding.messagesRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = chatAdapter
        }
    }

    private fun setupClickListeners() {
        binding.goButton.setOnClickListener {
            loginUser()
        }

        binding.sendButton.setOnClickListener {
            sendMessage()
        }
    }

    private fun loginUser() {
        val enteredUsername = binding.usernameEditText.text.toString().trim()

        if (enteredUsername.isEmpty()) {
            Toast.makeText(this, "Please enter a username", Toast.LENGTH_SHORT).show()
            return
        }

        username = enteredUsername

        binding.loginContainer.visibility = View.GONE
        binding.chatContainer.visibility = View.VISIBLE
        binding.chatTitleTextView.text = "Chatting as $username"

        loadChatHistory()
    }

    private fun loadChatHistory() {
        lifecycleScope.launch {
            val savedMessages = database.chatMessageDao().getMessagesForUser(username)

            if (savedMessages.isEmpty()) {
                addBotMessage("Welcome $username! How can I help you today?")
            } else {
                chatAdapter.setMessages(savedMessages)
                scrollToLatestMessage()
            }
        }
    }

    private fun sendMessage() {
        val messageText = binding.messageEditText.text.toString().trim()

        if (messageText.isEmpty()) {
            return
        }

        addUserMessage(messageText)
        binding.messageEditText.text?.clear()

        binding.sendButton.isEnabled = false
        binding.sendButton.text = "..."

        lifecycleScope.launch {
            val result = geminiRepository.sendMessage(messageText)

            val botReply = result.getOrElse { exception ->
                "Error: ${exception.message ?: "Could not connect to the chatbot."}"
            }

            addBotMessage(botReply)

            binding.sendButton.isEnabled = true
            binding.sendButton.text = "➤"
        }
    }

    private fun addUserMessage(text: String) {
        val message = ChatMessage(
            username = username,
            text = text,
            isUser = true,
            timestamp = System.currentTimeMillis()
        )

        chatAdapter.addMessage(message)
        saveMessage(message)
        scrollToLatestMessage()
    }

    private fun addBotMessage(text: String) {
        val message = ChatMessage(
            username = username,
            text = text,
            isUser = false,
            timestamp = System.currentTimeMillis()
        )

        chatAdapter.addMessage(message)
        saveMessage(message)
        scrollToLatestMessage()
    }

    private fun saveMessage(message: ChatMessage) {
        lifecycleScope.launch {
            database.chatMessageDao().insertMessage(message)
        }
    }

    private fun scrollToLatestMessage() {
        if (messages.isNotEmpty()) {
            binding.messagesRecyclerView.scrollToPosition(messages.size - 1)
        }
    }
}