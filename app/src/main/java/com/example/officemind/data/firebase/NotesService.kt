package com.example.officemind.data.firebase

import com.example.officemind.data.mappers.toDomain
import com.example.officemind.data.mappers.toDto
import com.example.officemind.data.models.NoteDto
import com.example.officemind.domain.models.Note
import com.example.officemind.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseNotesService(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    private fun userNotesCollection() =
        firestore.collection(Constants.COLLECTION_USERS)
            .document(auth.currentUser!!.uid)
            .collection(Constants.COLLECTION_NOTES)

    suspend fun addNote(note: Note) {
        val dto = note.toDto()
        userNotesCollection()
            .document(dto.id)
            .set(dto)
            .await()
    }

    suspend fun deleteNote(noteId: String) {
        userNotesCollection()
            .document(noteId)
            .delete()
            .await()
    }

    suspend fun getNote(noteId: String): Note? {
        val uid = auth.currentUser?.uid
            ?: return null

        val snapshot = firestore
            .collection(Constants.COLLECTION_USERS)
            .document(uid)
            .collection(Constants.COLLECTION_NOTES)
            .document(noteId)
            .get()
            .await()

        return snapshot.toObject(NoteDto::class.java)?.toDomain()
    }

    suspend fun update(note: Note) {
        val dto = note.toDto()
        userNotesCollection()
            .document(dto.id)
            .set(dto)
            .await()
    }

    fun observeNotes(): Flow<List<Note>> = callbackFlow {
        val listener = userNotesCollection()
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else {
                    val dtos = snapshot?.toObjects(NoteDto::class.java) ?: emptyList()
                    val notes = dtos.map { it.toDomain() }
                    trySend(notes)
                }
            }

        awaitClose { listener.remove() }
    }
}
