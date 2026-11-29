package com.ridecrew.app.data.repo

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.ridecrew.app.data.model.EmergencyContact
import com.ridecrew.app.data.model.Medical
import com.ridecrew.app.data.model.UserProfile
import com.ridecrew.app.util.AppException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/** The signed-in user's own private profile (`users/{uid}`) and its public mirror. */
class UserRepository(
    private val auth: AuthRepository,
    private val db: FirebaseFirestore,
) {
    private fun uidOrThrow() = auth.currentUid ?: throw AppException("You are signed out. Log in again.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun publicDoc(uid: String) = db.collection("publicProfiles").document(uid)

    /** Live copy of my profile. Emits null while signed out. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeMe(): Flow<UserProfile?> = auth.authState.flatMapLatest { uid ->
        if (uid == null) flowOf(null)
        else userDoc(uid).snapshotFlow().map { it.toUser() }.catch { emit(null) }
    }

    suspend fun getMe(): UserProfile? = userDoc(uidOrThrow()).get().await().toUser()

    suspend fun updateProfile(name: String, city: String, bike: String, fuelRangeKm: Int) {
        val uid = uidOrThrow()
        val batch = db.batch()
        batch.update(
            userDoc(uid),
            mapOf("name" to name.trim(), "city" to city.trim(), "bike" to bike.trim(), "fuelRangeKm" to fuelRangeKm),
        )
        batch.update(publicDoc(uid), mapOf("name" to name.trim(), "city" to city.trim()))
        batch.commit().await()
    }

    suspend fun saveEmergency(contacts: List<EmergencyContact>, medical: Medical) {
        val uid = uidOrThrow()
        userDoc(uid).update(
            mapOf(
                "emergencyContacts" to contacts.map { mapOf("name" to it.name, "phone" to it.phone, "primary" to it.primary) },
                "medical" to mapOf("bloodType" to medical.bloodType.trim(), "notes" to medical.notes.trim()),
            ),
        ).await()
    }

    /** Blocks a rider: removes them from my friends and publishes the block so they cannot find or invite me. */
    suspend fun block(targetUid: String) {
        val uid = uidOrThrow()
        val batch = db.batch()
        batch.update(userDoc(uid), mapOf("blocked" to FieldValue.arrayUnion(targetUid), "friends" to FieldValue.arrayRemove(targetUid)))
        batch.update(publicDoc(uid), "blockedUids", FieldValue.arrayUnion(targetUid))
        batch.commit().await()
    }

    suspend fun unblock(targetUid: String) {
        val uid = uidOrThrow()
        val batch = db.batch()
        batch.update(userDoc(uid), "blocked", FieldValue.arrayRemove(targetUid))
        batch.update(publicDoc(uid), "blockedUids", FieldValue.arrayRemove(targetUid))
        batch.commit().await()
    }

    suspend fun report(targetUid: String, reason: String) {
        val uid = uidOrThrow()
        db.collection("reports").add(
            mapOf("from" to uid, "target" to targetUid, "reason" to reason.trim(), "createdAt" to FieldValue.serverTimestamp()),
        ).await()
    }

    /** A free-form problem report that is not about a person. Stored in the same collection with target "app". */
    suspend fun reportProblem(text: String) = report("app", text)
}
