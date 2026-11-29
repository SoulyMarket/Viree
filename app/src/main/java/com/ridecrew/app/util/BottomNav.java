/*
 * Projet       : Viree
 * Fichier      : BottomNav.java
 * Description  : Barre de navigation du bas (Rides, Chats, Map, Profile) : onglet actif en pastille, rebond et navigation par Intent.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.util;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.ridecrew.app.R;
import com.ridecrew.app.activity.ChatsActivity;
import com.ridecrew.app.activity.HomeActivity;
import com.ridecrew.app.activity.MapActivity;
import com.ridecrew.app.activity.ProfileActivity;

/** Configure l'inclusion {@code view_bottom_nav} d'un ecran. */
public final class BottomNav {
    public static final int NONE = -1;
    public static final int RIDES = 0;
    public static final int CHATS = 1;
    public static final int MAP = 2;
    public static final int PROFILE = 3;

    private static final int[] ITEM_IDS = {R.id.navRides, R.id.navChats, R.id.navMap, R.id.navProfile};
    private static final int[] ICON_IDS = {R.id.navRidesIcon, R.id.navChatsIcon, R.id.navMapIcon, R.id.navProfileIcon};
    private static final int[] LABEL_IDS = {R.id.navRidesLabel, R.id.navChatsLabel, R.id.navMapLabel, R.id.navProfileLabel};
    private static final Class<?>[] TARGETS = {HomeActivity.class, ChatsActivity.class, MapActivity.class, ProfileActivity.class};

    private BottomNav() { }

    public static void setup(final Activity activity, final int selected) {
        int accent = ContextCompat.getColor(activity, R.color.accent);
        int secondary = ContextCompat.getColor(activity, R.color.text_secondary);
        for (int i = 0; i < ITEM_IDS.length; i++) {
            View item = activity.findViewById(ITEM_IDS[i]);
            ImageView icon = activity.findViewById(ICON_IDS[i]);
            TextView label = activity.findViewById(LABEL_IDS[i]);
            int color = i == selected ? accent : secondary;
            icon.setColorFilter(color);
            label.setTextColor(color);
            item.setSelected(i == selected);
            if (i == selected) {
                icon.setBackgroundResource(R.drawable.bg_nav_pill);
                Motion.pop(icon);          // l'onglet actif "pousse" a l'ouverture de l'ecran
            }
            Motion.pressable(item);        // effet d'appui sur chaque onglet
            final int index = i;
            item.setOnClickListener(v -> open(activity, selected, index));
        }
    }

    private static void open(Activity from, int selected, int target) {
        if (target == selected && from.getClass() == TARGETS[target]) return;
        Intent intent = new Intent(from, TARGETS[target]);
        if (target == RIDES) {
            // Retour a l'accueil : on referme tout ce qui est au-dessus.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            from.startActivity(intent, fade(from));
        } else {
            from.startActivity(intent, fade(from));
            if (!(from instanceof HomeActivity)) from.finish();
        }
    }

    /** Entre onglets : fondu rapide (pas de glissement, ce ne sont pas des ecrans empiles). Vide si les animations sont coupees. */
    private static Bundle fade(Activity from) {
        return android.app.ActivityOptions.makeCustomAnimation(from, R.anim.fade_in, R.anim.fade_out).toBundle();
    }
}
