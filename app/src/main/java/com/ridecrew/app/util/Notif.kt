package com.ridecrew.app.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.ridecrew.app.MainActivity
import com.ridecrew.app.R
import com.ridecrew.app.data.model.Ride

/** Notification channels and the notifications that are not tied to a specific screen. */
object Notif {
    const val CH_INVITES = "invites"
    const val CH_ALARMS = "alarms"
    const val CH_RIDE = "ride"
    const val CH_ALERTS = "alerts"
    const val CH_CRASH = "crash"

    const val ID_RIDE_SERVICE = 1001
    const val ID_ALARM_BASE = 2000
    const val ID_CRASH = 3001
    const val ID_PARTY_ALERT_BASE = 4000
    const val ID_INVITE_BASE = 5000

    const val EXTRA_ROUTE = "route"

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val alarmAudio = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        nm.createNotificationChannel(
            NotificationChannel(CH_INVITES, "Ride invitations", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "When a friend invites you to a ride"
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_ALARMS, "Alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "The alarm that rings when a ride is about to start"
                setSound(alarmSound, alarmAudio)
                enableVibration(true)
                setBypassDnd(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_RIDE, "Active ride", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Shown while a ride is active and crash detection is running"
                setShowBadge(false)
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_ALERTS, "Party alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "A crash or SOS from someone in your party"
                setSound(alarmSound, alarmAudio)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_CRASH, "Crash alert", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Possible crash detected: you have a few seconds to say you're okay"
                setSound(alarmSound, alarmAudio)
                enableVibration(true)
                setBypassDnd(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
        )
    }

    fun canNotify(context: Context): Boolean =
        PermissionChecks.hasNotifications(context) && NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun openAppIntent(context: Context, route: String? = null, requestCode: Int = 0): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        if (route != null) intent.putExtra(EXTRA_ROUTE, route)
        return PendingIntent.getActivity(context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    @Suppress("MissingPermission") // canNotify() checks POST_NOTIFICATIONS first.
    fun notifyInvite(context: Context, ride: Ride, leaderName: String) {
        if (!canNotify(context)) return
        val text = "$leaderName invited you · ${Formatters.dayTime(ride.startMillis)}"
        val n = NotificationCompat.Builder(context, CH_INVITES)
            .setSmallIcon(R.drawable.ic_stat_ride)
            .setContentTitle(ride.title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openAppIntent(context, requestCode = ride.id.hashCode()))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .build()
        NotificationManagerCompat.from(context).notify(ID_INVITE_BASE + (ride.id.hashCode() and 0xFFF), n)
    }
}
