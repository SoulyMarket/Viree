package com.ridecrew.app.ui.nav

object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"

    // Onboarding after sign up: emergency contacts, then profile, then permissions.
    const val ONB_CONTACTS = "onboarding/contacts"
    const val ONB_PROFILE = "onboarding/profile"
    const val ONB_PERMISSIONS = "onboarding/permissions"

    // Bottom navigation tabs
    const val RIDES = "rides"
    const val CHATS = "chats"
    const val MAP = "map"
    const val PROFILE = "profile"

    const val CONTACTS = "contacts"
    const val FRIENDS = "friends"
    const val HISTORY = "history"
    const val HISTORY_DETAIL = "history/{entryId}"
    const val SETTINGS = "settings"
    const val PERMISSIONS = "permissions"
    const val PLAN = "plan"
    const val ROUTE_PREVIEW = "routes"
    const val RIDE = "ride/{rideId}"
    const val CHAT = "chat/{rideId}"
    const val PRECHECK = "precheck/{rideId}"
    const val LIVE = "live/{rideId}"

    fun ride(id: String) = "ride/$id"
    fun chat(id: String) = "chat/$id"
    fun precheck(id: String) = "precheck/$id"
    fun live(id: String) = "live/$id"
    fun historyDetail(id: String) = "history/$id"

    /** Which bottom tab a route belongs to, so the right tab stays highlighted on nested screens. */
    fun tabFor(route: String?): String? = when {
        route == null -> null
        route == RIDES || route == PLAN || route == ROUTE_PREVIEW || route.startsWith("ride/") || route.startsWith("precheck/") -> RIDES
        route == CHATS || route.startsWith("chat/") -> CHATS
        route == MAP -> MAP
        route == PROFILE || route == CONTACTS || route == FRIENDS || route.startsWith("history") ||
            route == SETTINGS || route == PERMISSIONS -> PROFILE
        else -> null
    }

    /** Auth, onboarding and the live ride screen hide the bottom bar. */
    fun hidesBottomBar(route: String?): Boolean = route == null || route == LOGIN || route == SIGNUP ||
        route.startsWith("onboarding/") || route.startsWith("live/")
}
