package com.example.officemind.data.repository

import com.example.officemind.data.mappers.toDomain
import com.example.officemind.data.models.ChatMessageDto
import com.example.officemind.domain.models.ChatMessage
import com.example.officemind.domain.repository.AiRepository
import com.example.officemind.utils.Constants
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
    private val auth: FirebaseAuth,
    private val model: GenerativeModel
) : AiRepository {

    private fun userChatCollection() =
        firestore.collection(Constants.COLLECTION_USERS)
            .document(auth.currentUser!!.uid)
            .collection(Constants.COLLECTION_CHAT_HISTORY)

    override fun getChatHistory(): Flow<List<ChatMessage>> = callbackFlow {
        val listener = userChatCollection()
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error == null) {
                    val dtos = snapshot?.toObjects(ChatMessageDto::class.java) ?: emptyList()
                    val messages = dtos.map { it.toDomain() }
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
        if (snapshot.isEmpty) return
        
        val batch = firestore.batch()
        for (doc in snapshot.documents) {
            batch.delete(doc.reference)
        }
        batch.commit().await()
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
