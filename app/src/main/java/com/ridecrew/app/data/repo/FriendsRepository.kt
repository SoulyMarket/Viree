package com.ridecrew.app.data.repo

import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.ridecrew.app.data.model.FriendRequest
import com.ridecrew.app.data.model.PublicProfile
import com.ridecrew.app.data.model.RequestStatus
import com.ridecrew.app.util.AppException
import com.ridecrew.app.util.PhoneUtils
import com.ridecrew.app.util.UsernameRules
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/** Search, friend requests and the friends list. */
class FriendsRepository(
    private val auth: AuthRepository,
    private val users: UserRepository,
    private val db: FirebaseFirestore,
) {
    private fun uidOrThrow() = auth.currentUid ?: throw AppException("You are signed out. Log in again.")
    private val requests get() = db.collection("friendRequests")

    /** Public profiles for a list of uids, fetched in chunks of 10 (the `in` query limit). */
    suspend fun profilesFor(uids: List<String>): List<PublicProfile> = coroutineScope {
        uids.distinct().chunked(10).map { chunk ->
            async {
                db.collection("publicProfiles").whereIn(FieldPath.documentId(), chunk).get().await()
                    .documents.mapNotNull { it.toPublicProfile() }
            }
        }.awaitAll().flatten()
    }

    /** My friends. Riders who have blocked me are left out, so a block works from both sides. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeFriends(): Flow<List<PublicProfile>> {
        val me = auth.currentUid
        return users.observeMe()
            .map { it?.friends.orEmpty() }
            .distinctUntilChanged()
            .flatMapLatest { uids ->
                kotlinx.coroutines.flow.flow {
                    emit(if (uids.isEmpty()) emptyList() else profilesFor(uids).filter { me == null || me !in it.blockedUids }.sortedBy { it.name.lowercase() })
                }
            }
            .catch { emit(emptyList()) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeBlocked(): Flow<List<PublicProfile>> = users.observeMe()
        .map { it?.blocked.orEmpty() }
        .distinctUntilChanged()
        .flatMapLatest { uids ->
            kotlinx.coroutines.flow.flow { emit(if (uids.isEmpty()) emptyList() else profilesFor(uids)) }
        }
        .catch { emit(emptyList()) }

    /** Pending requests sent to me. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeIncoming(): Flow<List<FriendRequest>> = auth.authState.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList())
        else requests.whereEqualTo("to", uid).whereEqualTo("status", RequestStatus.PENDING).snapshotFlow()
            .map { snap -> snap.documents.mapNotNull { it.toFriendRequest() } }
            .catch { emit(emptyList()) }
    }

    /** Requests I sent, with their current status. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeOutgoing(): Flow<List<FriendRequest>> = auth.authState.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList())
        else requests.whereEqualTo("from", uid).snapshotFlow()
            .map { snap -> snap.documents.mapNotNull { it.toFriendRequest() } }
            .catch { emit(emptyList()) }
    }

    /**
     * Finds a rider by exact username or exact phone number. Riders you blocked, riders who blocked
     * you, and yourself are never returned.
     */
    suspend fun search(rawQuery: String): List<PublicProfile> {
        val me = uidOrThrow()
        val query = rawQuery.trim()
        if (query.isEmpty()) return emptyList()
        val profiles = db.collection("publicProfiles")
        val docs = if (PhoneUtils.looksLikePhone(query)) {
            val normalized = PhoneUtils.normalize(query)
            profiles.whereEqualTo("phoneHash", PhoneUtils.hash(normalized)).limit(5).get().await()
        } else {
            profiles.whereEqualTo("username", UsernameRules.normalize(query)).limit(5).get().await()
        }
        val myBlocked = users.getMe()?.blocked.orEmpty()
        return docs.documents.mapNotNull { it.toPublicProfile() }
            .filter { it.id != me && me !in it.blockedUids && it.id !in myBlocked }
    }

    /** Request ids are "from_to", so the same pair can never have two requests. */
    suspend fun sendRequest(target: PublicProfile, myName: String, myUsername: String) {
        val me = uidOrThrow()
        if (target.id == me) throw AppException("That's you.")
        val ref = requests.document("${me}_${target.id}")
        val existing = ref.get().await().toFriendRequest()
        if (existing != null && existing.status == RequestStatus.PENDING) throw AppException("You already sent a request to ${target.name}.")
        if (existing != null && existing.status == RequestStatus.ACCEPTED) throw AppException("You are already friends with ${target.name}.")
        // If they already asked me, accept theirs instead of creating a second request.
        val reverse = requests.document("${target.id}_$me").get().await().toFriendRequest()
        if (reverse != null && reverse.status == RequestStatus.PENDING) {
            accept(reverse)
            return
        }
        ref.set(
            mapOf(
                "from" to me,
                "to" to target.id,
                "fromName" to myName,
                "fromUsername" to myUsername,
                "status" to RequestStatus.PENDING,
                "createdAt" to FieldValue.serverTimestamp(),
            ),
        ).await()
    }

    suspend fun accept(request: FriendRequest) {
        val me = uidOrThrow()
        val batch = db.batch()
        batch.update(requests.document(request.id), "status", RequestStatus.ACCEPTED)
        batch.update(db.collection("users").document(me), "friends", FieldValue.arrayUnion(request.from))
        batch.commit().await()
    }

    suspend fun decline(request: FriendRequest) {
        requests.document(request.id).update("status", RequestStatus.DECLINED).await()
    }

    /**
     * The person who sent a request cannot write to the other person's document, so they add the new
     * friend to their own list once they see the request was accepted. Called whenever requests change.
     */
    suspend fun syncAcceptedOutgoing(outgoing: List<FriendRequest>, myFriends: List<String>, myBlocked: List<String>) {
        val me = auth.currentUid ?: return
        val missing = outgoing.filter { it.status == RequestStatus.ACCEPTED && it.to !in myFriends && it.to !in myBlocked }.map { it.to }
        if (missing.isEmpty()) return
        db.collection("users").document(me).update("friends", FieldValue.arrayUnion(*missing.toTypedArray())).await()
    }
}
