/*
 * Projet       : RideCrew
 * Fichier      : Ui.java
 * Description  : Petits utilitaires d'interface : Toast, conversion dp -> pixels, texte de statut des membres.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.util;

import android.content.Context;
import android.widget.Toast;

import androidx.annotation.StringRes;

import com.ridecrew.app.R;
import com.ridecrew.app.model.Member;

/** Fonctions d'aide communes aux ecrans. */
public final class Ui {
    private Ui() { }

    public static void toast(Context c, @StringRes int message) {
        Toast.makeText(c, message, Toast.LENGTH_SHORT).show();
    }

    public static void toast(Context c, String message) {
        Toast.makeText(c, message, Toast.LENGTH_SHORT).show();
    }

    /** Affiche l'ecran par-dessus le verrouillage et allume l'ecran (API 27+ : methodes dediees, sinon drapeaux de fenetre). */
    @SuppressWarnings("deprecation")
    public static void showOverLockScreen(android.app.Activity activity) {
        if (android.os.Build.VERSION.SDK_INT >= 27) {
            activity.setShowWhenLocked(true);
            activity.setTurnScreenOn(true);
        } else {
            activity.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
    }

    public static int dp(Context c, float dp) {
        return Math.round(dp * c.getResources().getDisplayMetrics().density);
    }

    public static String roleLabel(Context c, String role) {
        if (Member.ROLE_LEADER.equals(role)) return c.getString(R.string.role_leader);
        if (Member.ROLE_SWEEPER.equals(role)) return c.getString(R.string.role_sweeper);
        return c.getString(R.string.role_member);
    }

    public static String statusLabel(Context c, String status) {
        switch (status) {
            case Member.ACCEPTED: return c.getString(R.string.status_accepted);
            case Member.CONFIRMED: return c.getString(R.string.status_confirmed);
            case Member.DECLINED: return c.getString(R.string.status_declined);
            case Member.MISSED: return c.getString(R.string.status_missed);
            default: return c.getString(R.string.status_invited);
        }
    }
}
