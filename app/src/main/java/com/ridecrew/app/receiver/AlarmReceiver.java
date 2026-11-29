/*
 * Projet       : RideCrew
 * Fichier      : AlarmReceiver.java
 * Description  : Recepteur de l'alarme de depart : publie une notification prioritaire avec intention plein ecran vers AlarmActivity.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.receiver;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import com.ridecrew.app.R;
import com.ridecrew.app.RideCrewApp;
import com.ridecrew.app.activity.AlarmActivity;
import com.ridecrew.app.util.Extras;

/** Declenche par AlarmManager. Sur l'ecran verrouille, la full-screen intent ouvre AlarmActivity. */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        int rideId = intent.getIntExtra(Extras.RIDE_ID, 1);
        Intent open = new Intent(context, AlarmActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(Extras.RIDE_ID, rideId);
        PendingIntent fullScreen = PendingIntent.getActivity(context, rideId, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification n = new NotificationCompat.Builder(context, RideCrewApp.CHANNEL_ALARMS)
                .setSmallIcon(R.drawable.ic_stat_ride)
                .setContentTitle(context.getString(R.string.alarm_label))
                .setContentText(context.getString(R.string.alarm_notification_text))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setAutoCancel(true)
                .setContentIntent(fullScreen)
                .setFullScreenIntent(fullScreen, true)
                .build();
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        try {
            nm.notify(2000 + rideId, n);
        } catch (SecurityException ignored) {
            // Notifications refusees : l'alarme reste disponible depuis l'application.
        }
    }
}
