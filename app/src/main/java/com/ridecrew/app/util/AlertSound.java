/*
 * Projet       : RideCrew
 * Fichier      : AlertSound.java
 * Description  : Sonnerie et vibration d'alerte sur le flux alarme (ecran d'alarme et ecran de crash), avec arret propre.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.util;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

/** Joue la sonnerie d'alarme par defaut en boucle et fait vibrer le telephone, jusqu'a {@link #stop()}. */
public final class AlertSound {
    private final Context context;
    private Ringtone ringtone;
    private Vibrator vibrator;
    private int previousVolume = -1;

    public AlertSound(Context context) {
        this.context = context.getApplicationContext();
    }

    /** @param maxVolume monte le volume du flux alarme au maximum (ecran de crash). */
    public void start(boolean maxVolume) {
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (maxVolume && audio != null) {
            previousVolume = audio.getStreamVolume(AudioManager.STREAM_ALARM);
            audio.setStreamVolume(AudioManager.STREAM_ALARM, audio.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0);
        }
        try {
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            ringtone = RingtoneManager.getRingtone(context, uri);
            if (ringtone != null) {
                ringtone.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build());
                if (Build.VERSION.SDK_INT >= 28) ringtone.setLooping(true);
                ringtone.play();
            }
        } catch (Exception ignored) {
            // Pas de sonnerie disponible : l'ecran reste utilisable.
        }
        try {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createWaveform(new long[]{0, 700, 400}, 0));
            }
        } catch (Exception ignored) {
            // Vibration refusee : sans importance.
        }
    }

    public void stop() {
        try {
            if (ringtone != null && ringtone.isPlaying()) ringtone.stop();
        } catch (Exception ignored) {
            // deja arrete
        }
        ringtone = null;
        if (vibrator != null) vibrator.cancel();
        vibrator = null;
        if (previousVolume >= 0) {
            AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (audio != null) audio.setStreamVolume(AudioManager.STREAM_ALARM, previousVolume, 0);
            previousVolume = -1;
        }
    }
}
