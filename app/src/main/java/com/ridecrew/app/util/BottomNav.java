/*
 * Projet       : Viree
 * Fichier      : BottomNav.java
 * Description  : Barre de navigation du bas (Rides, Chats, Map, Profile) : bulle de selection qui glisse d'un onglet a l'autre, navigation par Intent.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.util;

import android.animation.Animator;
import android.animation.Keyframe;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.ridecrew.app.R;
import com.ridecrew.app.activity.ChatsActivity;
import com.ridecrew.app.activity.HomeActivity;
import com.ridecrew.app.activity.MapActivity;
import com.ridecrew.app.activity.ProfileActivity;

/**
 * Configure l'inclusion {@code view_bottom_nav} d'un ecran. Chaque onglet est une activite : pour que la bulle de
 * selection semble glisser d'un onglet a l'autre, l'ecran quitte transmet son index (Extras.NAV_FROM) et le nouvel
 * ecran place la bulle sous l'ancien onglet avant de la faire glisser sous le sien.
 */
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
    private static final long SLIDE_MS = 280;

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
            Motion.pressable(item);        // effet d'appui sur chaque onglet
            final int index = i;
            item.setOnClickListener(v -> open(activity, selected, index));
        }
        placeBubble(activity, selected, activity.getIntent().getIntExtra(Extras.NAV_FROM, NONE));
    }

    /** Fait glisser la bulle de l'onglet {@code from} vers l'onglet {@code selected} (ecran deja ouvert, ramene au premier plan). */
    public static void animateFrom(Activity activity, int selected, int from) {
        View bubble = activity.findViewById(R.id.navBubble);
        if (bubble == null || bubble.getWidth() == 0 || from == NONE || from == selected || !Motion.enabled()) return;
        bubble.setTranslationX(xFor(activity, from));
        slide(activity, selected);
    }

    /** Pose la bulle sous l'onglet actif des que la barre est mesuree (et apres chaque changement de largeur). */
    private static void placeBubble(final Activity activity, final int selected, final int from) {
        final View nav = activity.findViewById(R.id.bottomNav);
        final View bubble = activity.findViewById(R.id.navBubble);
        if (nav == null || bubble == null) return;
        final boolean[] first = {true};
        nav.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int width = r - l;
            if (width <= 0 || (!first[0] && width == or - ol)) return;
            boolean animate = first[0] && from != NONE && from != selected && Motion.enabled();
            first[0] = false;
            if (animate) {
                bubble.setTranslationX(xFor(activity, from));
                slide(activity, selected);
            } else {
                bubble.setTranslationX(xFor(activity, selected));
            }
        });
    }

    /**
     * Translation de la bulle pour que son centre tombe exactement sur le centre de l'icone de l'onglet {@code tab}.
     * La bulle est placee au bord du cadre (apres son remplissage) : on retranche sa position de depart, sinon elle
     * serait decalee de la valeur du remplissage de la barre (8dp) vers la droite.
     */
    private static float xFor(Activity activity, int tab) {
        View bubble = activity.findViewById(R.id.navBubble);
        View item = activity.findViewById(ITEM_IDS[tab]);
        View icon = activity.findViewById(ICON_IDS[tab]);
        float iconCenter = activity.findViewById(R.id.navItems).getLeft() + item.getLeft() + icon.getLeft() + icon.getWidth() / 2f;
        return iconCenter - bubble.getWidth() / 2f - bubble.getLeft();
    }

    /** Glissement "liquide" : la bulle s'etire un peu en route puis reprend sa forme. */
    private static void slide(Activity activity, int selected) {
        final View bubble = activity.findViewById(R.id.navBubble);
        Object running = bubble.getTag(R.id.navBubble);
        if (running instanceof Animator) ((Animator) running).cancel();
        PropertyValuesHolder x = PropertyValuesHolder.ofFloat(View.TRANSLATION_X, bubble.getTranslationX(), xFor(activity, selected));
        PropertyValuesHolder stretch = PropertyValuesHolder.ofKeyframe(View.SCALE_X,
                Keyframe.ofFloat(0f, 1f), Keyframe.ofFloat(0.5f, 1.22f), Keyframe.ofFloat(1f, 1f));
        PropertyValuesHolder squash = PropertyValuesHolder.ofKeyframe(View.SCALE_Y,
                Keyframe.ofFloat(0f, 1f), Keyframe.ofFloat(0.5f, 0.9f), Keyframe.ofFloat(1f, 1f));
        ObjectAnimator a = ObjectAnimator.ofPropertyValuesHolder(bubble, x, stretch, squash);
        a.setDuration(SLIDE_MS);
        a.setInterpolator(AnimationUtils.loadInterpolator(activity, R.interpolator.ios_ease));
        bubble.setTag(R.id.navBubble, a);
        a.start();
    }

    private static void open(Activity from, int selected, int target) {
        if (target == selected && from.getClass() == TARGETS[target]) return;
        Intent intent = new Intent(from, TARGETS[target]).putExtra(Extras.NAV_FROM, selected);
        if (target == RIDES) {
            // Retour a l'accueil : on referme tout ce qui est au-dessus.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            from.startActivity(intent);
        } else {
            from.startActivity(intent);
            if (!(from instanceof HomeActivity)) from.finish();
        }
        // Entre onglets : fondu enchaine (pas de glissement, ce ne sont pas des ecrans empiles).
        from.overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }
}
