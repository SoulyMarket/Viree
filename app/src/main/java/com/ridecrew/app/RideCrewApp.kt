package com.ridecrew.app

import android.app.Application
import com.ridecrew.app.util.Notif

class RideCrewApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        Notif.createChannels(this)
        container = AppContainer(this)
        container.onAppStart()
    }
}
