package com.ridecrew.app.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Exclude

/*
 * Firestore documents. Every property has a default so Firestore can build the object by
 * reflection. Names never start with "is" (Firestore's bean mapper handles those badly).
 * `id` is the document id, filled in after reading, and is not stored in the document.
 */

data class EmergencyContact(
    val name: String = "",
    val phone: String = "",
    val primary: Boolean = false,
)

data class Medical(
    val bloodType: String = "",
    val notes: String = "",
)

data class UserProfile(
    @get:Exclude val id: String = "",
    val name: String = "",
    val username: String = "",
    val phone: String = "",
    val city: String = "",
    val bike: String = "",
    val fuelRangeKm: Int = 0,
    val emergencyContacts: List<EmergencyContact> = emptyList(),
    val medical: Medical = Medical(),
    val friends: List<String> = emptyList(),
    val blocked: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
)

/** Public mirror of a user: the only fields other signed-in users may read. No phone number. */
data class PublicProfile(
    @get:Exclude val id: String = "",
    val name: String = "",
    val username: String = "",
    val city: String = "",
    val phoneHash: String = "",
    val blockedUids: List<String> = emptyList(),
)

data class FriendRequest(
    @get:Exclude val id: String = "",
    val from: String = "",
    val to: String = "",
    val fromName: String = "",
    val fromUsername: String = "",
    val status: String = "pending",
    val createdAt: Timestamp? = null,
)

object RequestStatus {
    const val PENDING = "pending"
    const val ACCEPTED = "accepted"
    const val DECLINED = "declined"
}

data class PlaceRef(
    val name: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
)

data class MeetingPoint(
    val text: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
)

data class LatLngPoint(
    val lat: Double = 0.0,
    val lng: Double = 0.0,
)

data class RouteStep(
    val instruction: String = "",
    val distanceM: Double = 0.0,
    val wayPointIndex: Int = 0,
)

data class RouteData(
    val mode: String = RoadMode.FASTEST,
    val distanceM: Double = 0.0,
    val durationS: Double = 0.0,
    val ascentM: Double = 0.0,
    val points: List<LatLngPoint> = emptyList(),
    val steps: List<RouteStep> = emptyList(),
    val why: String = "",
)

object RoadMode {
    const val FASTEST = "fastest"
    const val MOUNTAIN = "mountain"
    const val EMPTY = "empty"
    const val CURVY = "curvy"
    const val OFFROAD = "offroad"

    val all = listOf(FASTEST, MOUNTAIN, EMPTY, CURVY, OFFROAD)

    fun label(mode: String) = when (mode) {
        FASTEST -> "Fastest"
        MOUNTAIN -> "Mountain"
        EMPTY -> "Empty roads"
        CURVY -> "Curvy"
        OFFROAD -> "Off-road"
        else -> mode.replaceFirstChar { it.uppercase() }
    }

    fun hint(mode: String) = when (mode) {
        FASTEST -> "Most direct"
        MOUNTAIN -> "Curves and elevation"
        EMPTY -> "Prefer minor roads"
        CURVY -> "Twisty, low traffic"
        OFFROAD -> "Tracks and gravel"
        else -> ""
    }
}

data class Member(
    val name: String = "",
    val status: String = MemberStatus.INVITED,
    val role: String = MemberRole.MEMBER,
)

object MemberStatus {
    const val INVITED = "invited"
    const val ACCEPTED = "accepted"
    const val DECLINED = "declined"
    const val CONFIRMED = "confirmed"
    const val MISSED = "missed"
    const val RIDING = "riding"
    const val LEFT = "left"
    const val FINISHED = "finished"
}

object MemberRole {
    const val LEADER = "leader"
    const val SWEEPER = "sweeper"
    const val MEMBER = "member"
}

object RideStatus {
    const val SCHEDULED = "scheduled"
    const val ACTIVE = "active"
    const val ENDED = "ended"
    const val CANCELLED = "cancelled"
}

data class Ride(
    @get:Exclude val id: String = "",
    val title: String = "",
    val leaderId: String = "",
    val sweeperId: String? = null,
    val startAt: Timestamp = Timestamp.now(),
    val status: String = RideStatus.SCHEDULED,
    val lateJoinAllowed: Boolean = true,
    val meetingPoint: MeetingPoint = MeetingPoint(),
    val stops: List<String> = emptyList(),
    val start: PlaceRef = PlaceRef(),
    val destination: PlaceRef = PlaceRef(),
    val route: RouteData? = null,
    val memberIds: List<String> = emptyList(),
    val members: Map<String, Member> = emptyMap(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun statusOf(uid: String): String? = members[uid]?.status
    fun isLeader(uid: String) = leaderId == uid
    @get:Exclude val startMillis: Long get() = startAt.toDate().time
}

object MessageType {
    const val TEXT = "text"
    const val SIGNAL = "signal"
    const val SYSTEM = "system"
}

data class ChatMessage(
    @get:Exclude val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val type: String = MessageType.TEXT,
    val text: String = "",
    val createdAt: Timestamp? = null,
)

data class LocationDoc(
    @get:Exclude val uid: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val speedKmh: Double = 0.0,
    val bearing: Double = 0.0,
    val updatedAt: Timestamp? = null,
    val battery: Int = -1,
)

object AlertType {
    const val CRASH = "crash"
    const val SOS = "sos"
    const val SAFE = "safe"
}

data class RideAlert(
    @get:Exclude val id: String = "",
    val uid: String = "",
    val name: String = "",
    val type: String = AlertType.CRASH,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val createdAt: Timestamp? = null,
)

data class RideRating(
    val surface: String = "",
    val traffic: String = "",
    val stars: Int = 0,
)

data class HistoryEntry(
    @get:Exclude val id: String = "",
    val rideTitle: String = "",
    val mode: String = "",
    val startedAt: Timestamp? = null,
    val endedAt: Timestamp? = null,
    val distanceKm: Double = 0.0,
    val movingTimeS: Long = 0,
    val topSpeedKmh: Double = 0.0,
    val track: List<LatLngPoint> = emptyList(),
    val rating: RideRating? = null,
)
