package com.ridecrew.app

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ridecrew.app.data.repo.AuthRepository
import com.ridecrew.app.data.repo.ChatRepository
import com.ridecrew.app.data.repo.FriendsRepository
import com.ridecrew.app.data.repo.RideRepository
import com.ridecrew.app.data.repo.UserRepository
import com.ridecrew.app.data.settings.SettingsRepository
import com.ridecrew.app.util.SmsSender
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Manual dependency injection (no Hilt). One instance lives in [RideCrewApp]; screens get it
 * through [LocalAppContainer] and build their ViewModels with [appViewModel].
 */
class AppContainer(val app: Application) {
    /** False when google-services.json is missing: the app then explains how to set Firebase up. */
    val firebaseReady: Boolean = FirebaseApp.getApps(app).isNotEmpty() || FirebaseApp.initializeApp(app) != null

    /** Lives as long as the process. Used for work that must outlive any one screen. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settings = SettingsRepository(app)
    val sms = SmsSender(app)

    private val firebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    val auth: AuthRepository by lazy { AuthRepository(firebaseAuth, firestore) }
    val users: UserRepository by lazy { UserRepository(auth, firestore) }
    val friends: FriendsRepository by lazy { FriendsRepository(auth, users, firestore) }
    val chat: ChatRepository by lazy { ChatRepository(auth, users, firestore) }
    val rides: RideRepository by lazy { RideRepository(auth, chat, firestore) }

    val session: SessionManager by lazy { SessionManager(this, appScope) }

    /** Called once from [RideCrewApp.onCreate]. */
    fun onAppStart() {
        if (firebaseReady) session.start()
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> { error("AppContainer not provided") }

/** Creates a ViewModel with the container injected. Use [key] when it depends on an argument. */
@Composable
inline fun <reified VM : ViewModel> appViewModel(key: String? = null, crossinline build: (AppContainer) -> VM): VM {
    val container = LocalAppContainer.current
    return viewModel(
        key = key,
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = build(container) as T
        },
    )
}
