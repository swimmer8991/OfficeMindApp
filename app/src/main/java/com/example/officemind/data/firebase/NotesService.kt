package com.example.officemind.data.firebase

import com.example.officemind.domain.models.Note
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
        firestore.collection("users")
            .document(auth.currentUser!!.uid)
            .collection("notes")

    suspend fun addNote(note: Note) {
        userNotesCollection()
            .document(note.id)
            .set(note)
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
            .collection("users")
            .document(uid)
            .collection("notes")
            .document(noteId)
            .get()
            .await()

        return snapshot.toObject(Note::class.java)
    }

    suspend fun update(note: Note) {
        firestore.collection("notes")
            .document(note.id)
            .set(note)
            .await()
    }

    fun observeNotes(): Flow<List<Note>> = callbackFlow {
        val listener = userNotesCollection()
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else {
                    val notes = snapshot?.toObjects(Note::class.java) ?: emptyList()
                    trySend(notes)
                }
            }

        awaitClose { listener.remove() }
    }
}
