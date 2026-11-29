package com.ridecrew.app.data.repo

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.ridecrew.app.data.model.MeetingPoint
import com.ridecrew.app.data.model.Member
import com.ridecrew.app.data.model.MemberRole
import com.ridecrew.app.data.model.MemberStatus
import com.ridecrew.app.data.model.PlaceRef
import com.ridecrew.app.data.model.PublicProfile
import com.ridecrew.app.data.model.Ride
import com.ridecrew.app.data.model.RideStatus
import com.ridecrew.app.data.model.RouteData
import com.ridecrew.app.util.AppException
import com.ridecrew.app.util.Formatters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/** Everything the creator chooses when planning a ride. */
data class RideDraft(
    val title: String,
    val start: PlaceRef,
    val destination: PlaceRef,
    val startAt: Timestamp,
    val meetingPoint: MeetingPoint,
    val stops: List<String>,
    val route: RouteData?,
)

/**
 * Rides and their members. Members' statuses live inside the ride document (`members.{uid}.status`),
 * and every change that other people should notice also writes a system chat message.
 */
class RideRepository(
    private val auth: AuthRepository,
    private val chat: ChatRepository,
    private val db: FirebaseFirestore,
) {
    private val rides get() = db.collection("rides")
    private fun uid() = auth.currentUid ?: throw AppException("You are signed out. Log in again.")

    /** Every ride I am a member of (invited or not), soonest first. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeMyRides(): Flow<List<Ride>> = auth.authState.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList())
        else rides.whereArrayContains("memberIds", uid).snapshotFlow()
            .map { snap -> snap.documents.mapNotNull { it.toRide() }.sortedBy { it.startMillis } }
    }

    /** Live copy of one ride. Emits null if it was deleted or I was removed from it. */
    fun observeRide(rideId: String): Flow<Ride?> = rides.document(rideId).snapshotFlow().map { it.toRide() }

    suspend fun getRide(rideId: String): Ride? = rides.document(rideId).get().await().toRide()

    suspend fun createRide(draft: RideDraft, invitees: List<PublicProfile>, myName: String): String {
        val me = uid()
        val members = linkedMapOf(me to Member(myName, MemberStatus.ACCEPTED, MemberRole.LEADER))
        invitees.filter { it.id != me }.forEach { members[it.id] = Member(it.name, MemberStatus.INVITED, MemberRole.MEMBER) }
        val now = Timestamp.now()
        val ride = Ride(
            title = draft.title.trim(),
            leaderId = me,
            sweeperId = null,
            startAt = draft.startAt,
            status = RideStatus.SCHEDULED,
            lateJoinAllowed = true,
            meetingPoint = draft.meetingPoint,
            stops = draft.stops,
            start = draft.start,
            destination = draft.destination,
            route = draft.route,
            memberIds = members.keys.toList(),
            members = members,
            createdAt = now,
            updatedAt = now,
        )
        val ref = rides.document()
        ref.set(ride).await()
        chat.system(ref.id, "Party created for ${Formatters.dayTime(draft.startAt.toDate().time)}")
        return ref.id
    }

    /** Accepting joins the party. Declining removes the person from the ride and its chat. */
    suspend fun respond(ride: Ride, accept: Boolean, myName: String) {
        val me = uid()
        val ref = rides.document(ride.id)
        if (accept) {
            ref.update("members.$me.status", MemberStatus.ACCEPTED, "updatedAt", FieldValue.serverTimestamp()).await()
            chat.system(ride.id, "$myName joined the party")
        } else {
            chat.system(ride.id, "$myName declined the invitation")
            ref.update(
                "members.$me.status", MemberStatus.DECLINED,
                "memberIds", FieldValue.arrayRemove(me),
                "updatedAt", FieldValue.serverTimestamp(),
            ).await()
        }
    }

    /** A non-leader leaves: they are removed from the ride but stay listed as "left". */
    suspend fun leave(ride: Ride, myName: String) {
        val me = uid()
        chat.system(ride.id, "$myName left the ride")
        val updates = mutableMapOf<String, Any?>(
            "members.$me.status" to MemberStatus.LEFT,
            "memberIds" to FieldValue.arrayRemove(me),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (ride.sweeperId == me) {
            updates["sweeperId"] = null
            updates["members.$me.role"] = MemberRole.MEMBER
        }
        rides.document(ride.id).update(updates).await()
    }

    /** Leader leaving cancels the ride for everyone. */
    suspend fun cancel(ride: Ride, myName: String) {
        chat.system(ride.id, "$myName cancelled the ride")
        rides.document(ride.id).update("status", RideStatus.CANCELLED, "updatedAt", FieldValue.serverTimestamp()).await()
    }

    suspend fun confirm(rideId: String, myName: String) {
        val me = uid()
        rides.document(rideId).update("members.$me.status", MemberStatus.CONFIRMED).await()
        chat.system(rideId, "$myName confirmed they're in")
    }

    /** Called when the alarm was ignored. Only changes someone who is still `accepted`. */
    suspend fun markMissed(rideId: String, myName: String) {
        val me = uid()
        val ride = getRide(rideId) ?: return
        if (ride.statusOf(me) != MemberStatus.ACCEPTED) return
        rides.document(rideId).update("members.$me.status", MemberStatus.MISSED).await()
        chat.system(rideId, "$myName missed the ride alarm")
    }

    suspend fun declineAtAlarm(rideId: String, myName: String) {
        val me = uid()
        chat.system(rideId, "$myName can't make it")
        rides.document(rideId).update("members.$me.status", MemberStatus.DECLINED, "memberIds", FieldValue.arrayRemove(me)).await()
    }

    suspend fun setSweeper(ride: Ride, newSweeper: String?) {
        val updates = mutableMapOf<String, Any?>("sweeperId" to newSweeper, "updatedAt" to FieldValue.serverTimestamp())
        ride.sweeperId?.let { old -> if (ride.members.containsKey(old)) updates["members.$old.role"] = MemberRole.MEMBER }
        if (newSweeper != null) updates["members.$newSweeper.role"] = MemberRole.SWEEPER
        rides.document(ride.id).update(updates).await()
        newSweeper?.let { chat.system(ride.id, "${ride.members[it]?.name ?: "A rider"} is now the sweeper (last rider)") }
    }

    suspend fun setLateJoin(rideId: String, allowed: Boolean) {
        rides.document(rideId).update("lateJoinAllowed", allowed, "updatedAt", FieldValue.serverTimestamp()).await()
    }

    /**
     * Changes the start time (and optionally the route). Everyone who had confirmed, or missed the alarm,
     * goes back to "accepted" and has to confirm again at the new time.
     */
    suspend fun reschedule(ride: Ride, newStart: Timestamp, newRoute: RouteData?) {
        val updates = mutableMapOf<String, Any?>("startAt" to newStart, "updatedAt" to FieldValue.serverTimestamp())
        if (newRoute != null) updates["route"] = newRoute
        ride.members.forEach { (id, m) ->
            if (m.status == MemberStatus.CONFIRMED || m.status == MemberStatus.MISSED) updates["members.$id.status"] = MemberStatus.ACCEPTED
        }
        rides.document(ride.id).update(updates).await()
        chat.system(ride.id, "Ride rescheduled to ${Formatters.dayTime(newStart.toDate().time)}. Please confirm again.")
    }

    /** Leader starts the ride: it becomes active and the leader is riding. */
    suspend fun startRide(ride: Ride, myName: String) {
        val me = uid()
        if (ride.leaderId != me) throw AppException("Only the leader can start the ride.")
        rides.document(ride.id).update(
            "status", RideStatus.ACTIVE, "members.$me.status", MemberStatus.RIDING, "updatedAt", FieldValue.serverTimestamp(),
        ).await()
        chat.system(ride.id, "$myName started the ride")
    }

    /**
     * Joins a ride that is already active. Confirmed riders may always join; people who never answered the
     * alarm (invited, missed, accepted) may only join late if the leader allowed it.
     */
    suspend fun joinRide(ride: Ride, myName: String) {
        val me = uid()
        if (ride.status != RideStatus.ACTIVE) throw AppException("The ride hasn't started yet.")
        val status = ride.statusOf(me)
        val late = status in listOf(MemberStatus.INVITED, MemberStatus.MISSED, MemberStatus.ACCEPTED)
        if (late && !ride.lateJoinAllowed) throw AppException("The leader turned off late joining for this ride.")
        rides.document(ride.id).update("members.$me.status", MemberStatus.RIDING).await()
        chat.system(ride.id, "$myName joined the ride")
    }

    suspend fun endRide(ride: Ride, myName: String) {
        rides.document(ride.id).update("status", RideStatus.ENDED, "updatedAt", FieldValue.serverTimestamp()).await()
        chat.system(ride.id, "$myName ended the ride")
    }

    suspend fun setMyStatus(rideId: String, status: String) {
        rides.document(rideId).update("members.${uid()}.status", status).await()
    }

    /** Anyone can leave the live ride early without leaving the party. */
    suspend fun leaveLiveRide(rideId: String, myName: String) {
        setMyStatus(rideId, MemberStatus.LEFT)
        chat.system(rideId, "$myName left the ride")
    }
}
