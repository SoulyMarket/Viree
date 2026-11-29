package com.ridecrew.app.ui.nav

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ridecrew.app.AppContainer
import com.ridecrew.app.LocalAppContainer
import com.ridecrew.app.ui.components.BottomTab
import com.ridecrew.app.ui.components.PlaceholderScreen
import com.ridecrew.app.ui.components.RcBottomBar
import com.ridecrew.app.ui.screens.auth.FirebaseMissingScreen
import com.ridecrew.app.ui.screens.auth.LoginScreen
import com.ridecrew.app.ui.screens.auth.SignupScreen
import com.ridecrew.app.ui.screens.contacts.ContactsScreen
import com.ridecrew.app.ui.screens.friends.FriendsScreen
import com.ridecrew.app.ui.screens.permissions.PermissionsScreen
import com.ridecrew.app.ui.screens.profile.ProfileScreen

private val tabs = listOf(
    BottomTab(Routes.RIDES, "Rides", "two_wheeler"),
    BottomTab(Routes.CHATS, "Chats", "chat_bubble"),
    BottomTab(Routes.MAP, "Map", "map"),
    BottomTab(Routes.PROFILE, "Profile", "person"),
)

@Composable
fun AppRoot(container: AppContainer) {
    CompositionLocalProvider(LocalAppContainer provides container) {
        if (!container.firebaseReady) {
            FirebaseMissingScreen()
            return@CompositionLocalProvider
        }
        val nav = rememberNavController()
        val backStack by nav.currentBackStackEntryAsState()
        val route = backStack?.destination?.route
        val start = remember { if (container.auth.currentUid != null) Routes.RIDES else Routes.LOGIN }

        // Signing out anywhere sends the person back to the login screen.
        val uid by container.auth.authState.collectAsStateWithLifecycle(initialValue = container.auth.currentUid)
        LaunchedEffect(uid) {
            if (uid == null && route != null && route != Routes.LOGIN && route != Routes.SIGNUP) {
                nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
            }
        }

        val showBar = !Routes.hidesBottomBar(route)
        Column(Modifier.fillMaxSize()) {
            // The bar below handles the navigation-bar inset, so screens above must not pad for it again.
            val contentModifier = if (showBar) Modifier.weight(1f).consumeWindowInsets(WindowInsets.navigationBars) else Modifier.weight(1f)
            androidx.compose.foundation.layout.Box(contentModifier) {
                AppNavHost(nav, start)
            }
            if (showBar) {
                RcBottomBar(tabs, Routes.tabFor(route)) { tab ->
                    nav.navigate(tab.route) {
                        popUpTo(Routes.RIDES) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        }
    }
}

private fun NavBackStackEntry.arg(name: String): String = arguments?.getString(name).orEmpty()

private fun rideArg() = listOf(navArgument("rideId") { type = NavType.StringType })

@Composable
private fun AppNavHost(nav: NavHostController, start: String) {
    val back: () -> Unit = { nav.popBackStack() }
    NavHost(navController = nav, startDestination = start) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoggedIn = { nav.navigate(Routes.RIDES) { popUpTo(0) { inclusive = true } } },
                onGoSignup = { nav.navigate(Routes.SIGNUP) },
            )
        }
        composable(Routes.SIGNUP) {
            SignupScreen(
                onSignedUp = { nav.navigate(Routes.ONB_CONTACTS) { popUpTo(0) { inclusive = true } } },
                onGoLogin = { nav.popBackStack() },
            )
        }

        composable(Routes.ONB_CONTACTS) {
            ContactsScreen(onboarding = true, onBack = {}, onDone = { nav.navigate(Routes.ONB_PROFILE) })
        }
        composable(Routes.ONB_PROFILE) {
            ProfileScreen(
                onboarding = true, onOpenContacts = {}, onOpenFriends = {}, onOpenHistory = {}, onOpenSettings = {}, onOpenPermissions = {},
                onDone = { nav.navigate(Routes.ONB_PERMISSIONS) },
            )
        }
        composable(Routes.ONB_PERMISSIONS) {
            PermissionsScreen(onboarding = true, onBack = {}, onDone = { nav.navigate(Routes.RIDES) { popUpTo(0) { inclusive = true } } })
        }

        composable(Routes.RIDES) { PlaceholderScreen("Your rides") }
        composable(Routes.CHATS) { PlaceholderScreen("Chats") }
        composable(Routes.MAP) { PlaceholderScreen("Map") }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onboarding = false,
                onOpenContacts = { nav.navigate(Routes.CONTACTS) },
                onOpenFriends = { nav.navigate(Routes.FRIENDS) },
                onOpenHistory = { nav.navigate(Routes.HISTORY) },
                onOpenSettings = { nav.navigate(Routes.SETTINGS) },
                onOpenPermissions = { nav.navigate(Routes.PERMISSIONS) },
                onDone = {},
            )
        }

        composable(Routes.CONTACTS) { ContactsScreen(onboarding = false, onBack = back, onDone = back) }
        composable(Routes.FRIENDS) { FriendsScreen(onBack = back, onPlanRide = { nav.navigate(Routes.PLAN) }) }
        composable(Routes.HISTORY) { PlaceholderScreen("Ride history", back) }
        composable(Routes.HISTORY_DETAIL) { PlaceholderScreen("Ride", back) }
        composable(Routes.SETTINGS) { PlaceholderScreen("Privacy and maps", back) }
        composable(Routes.PERMISSIONS) { PermissionsScreen(onboarding = false, onBack = back, onDone = back) }
        composable(Routes.PLAN) { PlaceholderScreen("Plan a ride", back) }
        composable(Routes.ROUTE_PREVIEW) { PlaceholderScreen("Route preview", back) }
        composable(Routes.RIDE, rideArg()) { PlaceholderScreen("Ride details", back) }
        composable(Routes.CHAT, rideArg()) { PlaceholderScreen("Party chat", back) }
        composable(Routes.PRECHECK, rideArg()) { PlaceholderScreen("Pre-ride check", back) }
        composable(Routes.LIVE, rideArg()) { PlaceholderScreen("Live ride") }
    }
}
