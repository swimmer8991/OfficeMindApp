package com.example.officemind.data.repository

import com.example.officemind.BuildConfig
import com.example.officemind.data.models.ChatMessageDto
import com.example.officemind.domain.models.ChatMessage
import com.example.officemind.domain.repository.AiRepository
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : AiRepository {

    private val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY,
        systemInstruction = content {
            text("You are OfficeMind, a helpful and professional corporate assistant.")
            text("You help employees with their daily tasks, notes, and general questions.")
            text("Keep your answers concise, professional, and friendly.")
        }
    )

    private fun userChatCollection() =
        firestore.collection("users")
            .document(auth.currentUser!!.uid)
            .collection("chat_history")

    override fun getChatHistory(): Flow<List<ChatMessage>> = callbackFlow {
        val listener = userChatCollection()
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error == null) {
                    val dtos = snapshot?.toObjects(ChatMessageDto::class.java) ?: emptyList()
                    val messages = dtos.map { dto ->
                        ChatMessage(
                            id = dto.id,
                            text = dto.text,
                            role = dto.role,
                            timestamp = dto.timestamp
                        )
                    }
                    trySend(messages)
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun saveMessage(text: String, role: String) {
        val message = ChatMessageDto(
            id = UUID.randomUUID().toString(),
            text = text,
            role = role,
            timestamp = System.currentTimeMillis()
        )
        userChatCollection().document(message.id).set(message).await()
    }

    override suspend fun clearChatHistory() {
        val snapshot = userChatCollection().get().await()
        for (doc in snapshot.documents) {
            doc.reference.delete()
        }
    }

    override fun sendMessageStream(history: List<ChatMessage>, userMessage: String): Flow<String> {
        val historyContent = history.map { msg ->
            content(role = msg.role) { text(msg.text) }
        }
        val chat = model.startChat(historyContent)
        return chat.sendMessageStream(userMessage).map { response ->
            response.text ?: ""
        }
    }
}
