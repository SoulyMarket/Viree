/*
 * Projet       : RideCrew
 * Fichier      : Prefs.java
 * Description  : Reglages locaux (SharedPreferences) : confidentialite, securite, duree du compte a rebours.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.util;

import android.content.Context;
import android.content.SharedPreferences;

/** Petit enrobage de SharedPreferences pour les reglages de l'application. */
public final class Prefs {
    private static final String FILE = "ridecrew_settings";

    public static final String SHARE_LOCATION = "share_location";
    public static final String MEDICAL_IN_ALERTS = "medical_in_alerts";
    public static final String CRASH_DETECTION = "crash_detection";
    public static final String SILENT_WARNING = "silent_warning";
    public static final String SMS_FALLBACK = "sms_fallback";
    public static final String COUNTDOWN = "countdown_seconds";
    public static final String USER_NAME = "user_name";

    public static final int DEFAULT_COUNTDOWN = 30;
    public static final int MIN_COUNTDOWN = 10;
    public static final int MAX_COUNTDOWN = 60;

    private Prefs() { }

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static boolean get(Context c, String key, boolean def) {
        return sp(c).getBoolean(key, def);
    }

    public static void set(Context c, String key, boolean value) {
        sp(c).edit().putBoolean(key, value).apply();
    }

    public static int countdownSeconds(Context c) {
        int v = sp(c).getInt(COUNTDOWN, DEFAULT_COUNTDOWN);
        return Math.max(MIN_COUNTDOWN, Math.min(MAX_COUNTDOWN, v));
    }

    public static void setCountdownSeconds(Context c, int seconds) {
        sp(c).edit().putInt(COUNTDOWN, Math.max(MIN_COUNTDOWN, Math.min(MAX_COUNTDOWN, seconds))).apply();
    }

    public static String getString(Context c, String key, String def) {
        return sp(c).getString(key, def);
    }

    public static void setString(Context c, String key, String value) {
        sp(c).edit().putString(key, value).apply();
    }

    public static String userName(Context c) {
        return sp(c).getString(USER_NAME, "Motard");
    }

    public static void setUserName(Context c, String name) {
        sp(c).edit().putString(USER_NAME, name).apply();
    }
}
