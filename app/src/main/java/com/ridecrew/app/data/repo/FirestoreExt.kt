package com.ridecrew.app.data.repo

import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.ridecrew.app.data.model.ChatMessage
import com.ridecrew.app.data.model.FriendRequest
import com.ridecrew.app.data.model.HistoryEntry
import com.ridecrew.app.data.model.LocationDoc
import com.ridecrew.app.data.model.PublicProfile
import com.ridecrew.app.data.model.Ride
import com.ridecrew.app.data.model.RideAlert
import com.ridecrew.app.data.model.UserProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** A live query as a Flow. The flow fails with the Firestore exception (for example permission denied). */
fun Query.snapshotFlow(): Flow<QuerySnapshot> = callbackFlow {
    val registration = addSnapshotListener { snapshot, error ->
        if (error != null) close(error) else if (snapshot != null) trySend(snapshot)
    }
    awaitClose { registration.remove() }
}

fun DocumentReference.snapshotFlow(): Flow<DocumentSnapshot> = callbackFlow {
    val registration = addSnapshotListener { snapshot, error ->
        if (error != null) close(error) else if (snapshot != null) trySend(snapshot)
    }
    awaitClose { registration.remove() }
}

// Document mappers: Firestore builds the object, then we attach the document id.
fun DocumentSnapshot.toUser(): UserProfile? = toObject(UserProfile::class.java)?.copy(id = id)
fun DocumentSnapshot.toPublicProfile(): PublicProfile? = toObject(PublicProfile::class.java)?.copy(id = id)
fun DocumentSnapshot.toFriendRequest(): FriendRequest? = toObject(FriendRequest::class.java)?.copy(id = id)
fun DocumentSnapshot.toRide(): Ride? = toObject(Ride::class.java)?.copy(id = id)
fun DocumentSnapshot.toMessage(): ChatMessage? =
    toObject(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.copy(id = id)
fun DocumentSnapshot.toLocationDoc(): LocationDoc? =
    toObject(LocationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.copy(uid = id)
fun DocumentSnapshot.toAlert(): RideAlert? =
    toObject(RideAlert::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.copy(id = id)
fun DocumentSnapshot.toHistory(): HistoryEntry? = toObject(HistoryEntry::class.java)?.copy(id = id)
