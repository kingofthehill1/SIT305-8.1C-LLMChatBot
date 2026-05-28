# LLM ChatBot App - SIT305 Task 8.1C

## Overview

This Android application was developed for SIT305 Credit Task 8.1C. The app allows a user to enter a username, open a chat interface, send messages, and receive replies from an AI-powered chatbot.

The purpose of the project is to demonstrate how an Android mobile application can integrate with a Large Language Model backend while also storing previous chat conversations locally on the device.

The app uses a simple login screen followed by a messaging screen. User and chatbot messages are displayed in chat bubbles with timestamps, and previous conversations are saved using Room database so they can be loaded again when the same username logs back in.

## Features

- Provide a username login screen
- Validate that the username field is not empty
- Open the chatbot screen after successful login
- Display the logged-in username on the chat screen
- Allow the user to type and send chat messages
- Connect to the Gemini API to generate chatbot responses
- Display user messages and chatbot messages in separate chat bubbles
- Align user messages to the right side of the screen
- Align chatbot messages to the left side of the screen
- Show timestamps on each message bubble
- Save every user and chatbot message locally using Room database
- Load previous chat history when the same username logs in again
- Keep chat histories separate for different usernames
- Show a temporary disabled send button state while the chatbot response is loading
- Display useful error text if the API key is missing or the chatbot request fails

## Technologies Used

- Kotlin
- Android Studio
- XML layouts
- Single Activity structure
- ViewBinding
- RecyclerView
- Room database
- Room Entity, DAO, and Database classes
- Kotlin coroutines
- LifecycleScope
- Retrofit
- Gson converter
- Gemini API
- Material Components
- Toast messages
- Local device storage through SQLite/Room

## App Screens

### Login Screen

The login screen is the first screen displayed when the app starts. It contains a welcome heading, a username input field, and a Go button.

The user must enter a username before continuing. If the username field is empty, the app displays a Toast message asking the user to enter a username.

Once a valid username is entered, the login layout is hidden and the chat layout is shown.

### Chat Screen

The chat screen contains the chatbot title, the current logged-in username, a RecyclerView for messages, a message input field, and a send button.

When the user sends a message, the app immediately displays the user's message in the RecyclerView and saves it to the local Room database. The message input field is then cleared.

The app then sends the user's message to the Gemini API through Retrofit. When a response is returned, the chatbot reply is displayed in the chat list and also saved to Room database.

### Chat Message Bubbles

Messages are displayed using a RecyclerView adapter. User messages and chatbot messages use different bubble backgrounds and alignment.

User messages are aligned to the right, while chatbot messages are aligned to the left. Each message bubble displays the message text and a timestamp formatted in a readable time format.

### Chat History

The app stores chat messages locally using Room database. Each message record contains the username, message text, sender type, and timestamp.

When the user logs in, the app checks whether that username already has saved messages. If saved messages exist, they are loaded back into the chat screen. If no messages exist for that username, the chatbot displays a welcome message.

This means each username has its own separate local chat history.

## App Data

### Chat Message Data

Each chat message contains:

- message ID
- username
- message text
- sender type
- timestamp

The sender type is stored as a Boolean value. A user message is saved with `isUser = true`, while a chatbot message is saved with `isUser = false`.

### Room Database Data

The app uses Room database for local chat storage. The database stores records in a `chat_messages` table.

The DAO provides functions for:

- inserting a new message
- retrieving all messages for a username
- clearing messages for a username

The messages are loaded in timestamp order so the conversation appears in the correct sequence.

### Gemini API Data

The app connects to the Gemini API using Retrofit. The user message is sent as a `generateContent` request, and the app reads the first returned candidate response as the chatbot reply.

The API key is stored locally in the developer's `local.properties` file and read into the app through `BuildConfig`.

## Key Kotlin Files

### MainActivity.kt

Controls the main flow of the app. It handles the login screen, chat screen, RecyclerView setup, button click events, sending messages, loading chat history, saving messages, and displaying chatbot responses.

### ChatMessage.kt

Defines the Room entity used for chat messages. It represents one saved message in the local database and includes the message ID, username, text, sender type, and timestamp.

### ChatMessageDao.kt

Defines the Room DAO used to access chat message records. It includes functions for inserting messages, loading messages for a specific username, and clearing messages for a username.

### ChatDatabase.kt

Defines the Room database used by the app. It creates the local database and provides access to the `ChatMessageDao`.

### ChatAdapter.kt

RecyclerView adapter used to display chat messages. It binds each message to the message row layout, formats timestamps, aligns bubbles based on sender type, and updates the message list.

### GeminiModels.kt

Contains the data classes used for Gemini API requests and responses. These classes represent the request body sent to Gemini and the response structure returned by the API.

### GeminiApiService.kt

Defines the Retrofit service interface for calling the Gemini `generateContent` endpoint.

### RetrofitClient.kt

Creates the Retrofit instance used to communicate with the Gemini API. It sets the base URL and Gson converter.

### GeminiRepository.kt

Handles the chatbot request logic. It checks that the Gemini API key exists, builds the request object, sends the message through Retrofit, reads the chatbot reply, and returns either the generated response or an error result.

## XML Layout Files

### activity_main.xml

Contains both the login layout and chat layout inside one activity screen. The login container is shown first, and the chat container is shown after a valid username is entered.

### item_message.xml

Defines the layout for an individual message row in the RecyclerView. It includes the message bubble, message text, and timestamp text.

## Drawable Files

### bg_app_gradient.xml

Defines the blue gradient background used by the app.

### bg_user_bubble.xml

Defines the bubble background for user messages.

### bg_bot_bubble.xml

Defines the bubble background for chatbot messages.

### bg_input.xml

Defines the rounded grey background used for input fields.

## How to Run

1. Open the project in Android Studio.
2. Allow Gradle to sync.
3. Add a Gemini API key to the project-level `local.properties` file.
4. Make sure the API key line uses the following format:

```properties
GEMINI_API_KEY=your_api_key_here
```

5. Select an emulator or physical Android device.
6. Click Run.
7. Enter a username on the login screen.
8. Send a message in the chat screen.
9. Confirm that the chatbot returns a response.

## Gemini API Key Setup

This app requires a Gemini API key to generate chatbot responses.

The key should be stored in the project-level `local.properties` file. This file should not be uploaded to GitHub.

Example:

```properties
sdk.dir=C\:\\Users\\YourName\\AppData\\Local\\Android\\Sdk
GEMINI_API_KEY=your_api_key_here
```

The Gradle file reads the API key from `local.properties` and exposes it to the app through `BuildConfig.GEMINI_API_KEY`.

## Testing Flow

The app can be tested using the following flow:

1. Open the app.
2. Confirm that the login screen appears.
3. Tap Go without entering a username.
4. Confirm that a Toast message asks the user to enter a username.
5. Enter a username such as `tph`.
6. Tap Go.
7. Confirm that the chat screen opens.
8. Confirm that the chat title displays the current username.
9. Send a simple message such as `Explain Kotlin in one sentence`.
10. Confirm that the user message appears on the right side.
11. Confirm that the send button is temporarily disabled while the chatbot response is loading.
12. Confirm that the chatbot response appears on the left side.
13. Confirm that both messages display timestamps.
14. Close the app completely.
15. Reopen the app.
16. Log in again using the same username.
17. Confirm that the previous chat messages are loaded from Room database.
18. Close the app again.
19. Reopen the app and log in with a different username such as `testuser`.
20. Confirm that this username starts with a separate chat history.

## Notes

This project uses Gemini as the LLM backend for chatbot responses. The app stores the API key locally through `local.properties` for assignment and testing purposes.

In a production application, direct API calls from the Android app would normally be replaced with a backend server. This would protect the API key more securely and allow better control over request limits, authentication, and logging.

The app uses Room database because the task requires chat history to persist locally using SQLite/Room. The stored chat messages remain available after the app is closed and reopened.