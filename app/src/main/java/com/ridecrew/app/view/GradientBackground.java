/*
 * Projet       : Viree
 * Fichier      : GradientBackground.java
 * Description  : Fabrique des fonds d'ecran : aplats unis (aucun degrade), couleur normale, alarme ou crash.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import com.ridecrew.app.R;

/**
 * Cree les fonds d'ecran. Le design de Viree n'utilise aucun degrade en dehors des boutons : chaque fond est donc
 * un aplat. Le nom de la classe est conserve pour ne pas toucher aux activites qui l'appellent.
 */
public final class GradientBackground {
    public static final int DEFAULT = 0;
    public static final int ALARM = 1;
    public static final int CRASH = 2;

    private GradientBackground() { }

    public static Drawable create(Context context, int kind) {
        int color;
        switch (kind) {
            case ALARM:
                color = R.color.bg_alarm;
                break;
            case CRASH:
                color = R.color.bg_crash;
                break;
            default:
                color = R.color.bg_page;
                break;
        }
        return new ColorDrawable(ContextCompat.getColor(context, color));
    }
}
