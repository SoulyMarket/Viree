/*
 * Projet       : Viree
 * Fichier      : Fmt.java
 * Description  : Formatage commun : heures, dates, distances, durees et libelles des modes de route.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.util;

import android.content.Context;

import com.ridecrew.app.R;
import com.ridecrew.app.data.FakeData;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Fonctions de mise en forme partagees par tous les ecrans. */
public final class Fmt {
    private Fmt() { }

    public static String time(long millis) {
        return new SimpleDateFormat("HH:mm", Locale.FRENCH).format(new Date(millis));
    }

    public static String dayTime(long millis) {
        return new SimpleDateFormat("EEE d MMM, HH:mm", Locale.FRENCH).format(new Date(millis));
    }

    public static String day(long millis) {
        return new SimpleDateFormat("EEE d MMM", Locale.FRENCH).format(new Date(millis));
    }

    /** "SAT 07:30" pour l'etiquette de la prochaine sortie. */
    public static String shortDayTime(long millis) {
        return new SimpleDateFormat("EEE HH:mm", Locale.FRENCH).format(new Date(millis)).toUpperCase(Locale.FRENCH);
    }

    /** Nombre de jours calendaires entre maintenant et la date visee (jamais negatif). */
    public static int daysUntil(long target, long now) {
        long a = startOfDay(now);
        long b = startOfDay(target);
        return (int) Math.max(0, Math.round((b - a) / (24.0 * 3600_000.0)));
    }

    private static long startOfDay(long millis) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(java.util.Calendar.HOUR_OF_DAY, 0);
        c.set(java.util.Calendar.MINUTE, 0);
        c.set(java.util.Calendar.SECOND, 0);
        c.set(java.util.Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static String km(double km) {
        return km >= 100 ? String.format(Locale.FRANCE, "%.0f km", km) : String.format(Locale.FRANCE, "%.1f km", km);
    }

    public static String duration(int minutes) {
        int h = minutes / 60;
        int m = minutes % 60;
        if (h == 0) return m + " min";
        if (m == 0) return h + " h";
        return h + " h " + m + " min";
    }

    /** "mm:ss" pour les chronometres. */
    public static String clock(long seconds) {
        return String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60);
    }

    public static String modeLabel(Context c, String mode) {
        switch (mode == null ? "" : mode) {
            case FakeData.MODE_MOUNTAIN: return c.getString(R.string.mode_mountain);
            case FakeData.MODE_OFFROAD: return c.getString(R.string.mode_offroad);
            case FakeData.MODE_EMPTY: return c.getString(R.string.mode_empty);
            case FakeData.MODE_CURVY: return c.getString(R.string.mode_curvy);
            default: return c.getString(R.string.mode_fastest);
        }
    }
}
