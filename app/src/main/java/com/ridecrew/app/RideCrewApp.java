/*
 * Projet       : RideCrew
 * Fichier      : RideCrewApp.java
 * Description  : Classe Application : cree le canal de notification « Alarmes » au demarrage et initialise les donnees fictives.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.ridecrew.app.data.FakeData;

import java.util.Locale;

public class RideCrewApp extends Application {
    public static final String CHANNEL_ALARMS = "alarms";

    @Override
    public void onCreate() {
        super.onCreate();
        // Application entierement en francais : textes, dates et boites de dialogue du systeme (DatePicker, TimePicker).
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fr"));
        Locale.setDefault(Locale.FRENCH);
        FakeData.init();
        createAlarmChannel();
    }

    private void createAlarmChannel() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        NotificationChannel channel = new NotificationChannel(CHANNEL_ALARMS, getString(R.string.channel_alarms), NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(getString(R.string.channel_alarms_description));
        channel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build());
        channel.enableVibration(true);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(channel);
    }
}
