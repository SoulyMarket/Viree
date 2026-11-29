package com.ridecrew.app.data.repo

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ridecrew.app.data.model.ChatMessage
import com.ridecrew.app.data.model.MessageType
import com.ridecrew.app.util.AppException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/** Real-time party chat: `rides/{rideId}/messages`. */
class ChatRepository(
    private val auth: AuthRepository,
    private val users: UserRepository,
    private val db: FirebaseFirestore,
) {
    private fun messages(rideId: String) = db.collection("rides").document(rideId).collection("messages")

    /** Latest 200 messages, oldest first. */
    fun observeMessages(rideId: String): Flow<List<ChatMessage>> =
        messages(rideId).orderBy("createdAt", Query.Direction.DESCENDING).limit(200).snapshotFlow()
            .map { snap -> snap.documents.mapNotNull { it.toMessage() }.reversed() }

    suspend fun send(rideId: String, text: String, type: String = MessageType.TEXT, senderName: String? = null) {
        val uid = auth.currentUid ?: throw AppException("You are signed out. Log in again.")
        val name = senderName ?: myName()
        messages(rideId).add(
            mapOf(
                "senderId" to uid,
                "senderName" to name,
                "type" to type,
                "text" to text.trim(),
                "createdAt" to FieldValue.serverTimestamp(),
            ),
        ).await()
    }

    /** A system line such as "Sara joined the party". Failure to post one never blocks the real action. */
    suspend fun system(rideId: String, text: String) {
        runCatching { send(rideId, text, MessageType.SYSTEM, senderName = "RideCrew") }
    }

    private suspend fun myName(): String = users.observeMe().first { it != null }?.name.orEmpty()
}
