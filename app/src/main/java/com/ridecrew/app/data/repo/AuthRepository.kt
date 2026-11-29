package com.ridecrew.app.data.repo

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.ridecrew.app.util.AppException
import com.ridecrew.app.util.PhoneUtils
import com.ridecrew.app.util.UsernameRules
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
) {
    val currentUid: String? get() = auth.currentUser?.uid

    /** Emits the signed-in uid, or null when signed out. */
    val authState: Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
    }

    /**
     * Creates the account, then claims the username (a `usernames/{name}` document, so two people
     * can never get the same one) and writes the private and public profile documents.
     * If the username is taken, the half-created account is deleted again.
     */
    suspend fun signUp(name: String, username: String, phone: String, email: String, password: String) {
        val uname = UsernameRules.normalize(username)
        val normalizedPhone = PhoneUtils.normalize(phone)
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: throw AppException("Account could not be created. Try again.")
        val uid = user.uid
        try {
            val claimed = db.runTransaction { tx ->
                val ref = db.collection("usernames").document(uname)
                if (tx.get(ref).exists()) {
                    false
                } else {
                    tx.set(ref, mapOf("uid" to uid))
                    true
                }
            }.await()
            if (!claimed) throw AppException("That username is taken. Pick another one.")

            val batch = db.batch()
            batch.set(
                db.collection("users").document(uid),
                hashMapOf(
                    "name" to name.trim(),
                    "username" to uname,
                    "phone" to normalizedPhone,
                    "city" to "",
                    "bike" to "",
                    "fuelRangeKm" to 0,
                    "emergencyContacts" to emptyList<Any>(),
                    "medical" to mapOf("bloodType" to "", "notes" to ""),
                    "friends" to emptyList<String>(),
                    "blocked" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(
                db.collection("publicProfiles").document(uid),
                hashMapOf(
                    "name" to name.trim(),
                    "username" to uname,
                    "city" to "",
                    "phoneHash" to PhoneUtils.hash(normalizedPhone),
                    "blockedUids" to emptyList<String>(),
                ),
            )
            batch.commit().await()
        } catch (e: Throwable) {
            runCatching { user.delete().await() }
            throw e
        }
    }

    fun signOut() = auth.signOut()
}
