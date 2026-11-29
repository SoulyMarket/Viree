/*
 * Projet       : RideCrew
 * Fichier      : Motion.java
 * Description  : Animations de l'application (inspirees de Framer Motion) : ressorts, entree en cascade, appui, rebond, pulsation.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.util;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;

import com.ridecrew.app.R;

import java.util.Locale;

/**
 * Boite a outils d'animation. Le principe est celui de Framer Motion : de vrais ressorts (raideur et amortissement)
 * plutot que des durees fixes, des entrees en cascade (stagger), un effet d'appui (whileTap) et des transitions de mise
 * en page. Toutes les animations sont coupees si l'utilisateur a desactive les animations dans les reglages Android.
 */
public final class Motion {
    private Motion() { }

    /** Faux si les animations sont desactivees (accessibilite) : on affiche alors l'etat final tout de suite. */
    public static boolean enabled() {
        return ValueAnimator.areAnimatorsEnabled();
    }

    private static float dp(View v, float dp) {
        return dp * v.getResources().getDisplayMetrics().density;
    }

    /** Lance un ressort sur une propriete de la vue (translation, echelle...). */
    public static void spring(View v, DynamicAnimation.ViewProperty property, float target, float stiffness, float damping) {
        SpringAnimation a = new SpringAnimation(v, property, target);
        a.getSpring().setStiffness(stiffness).setDampingRatio(damping);
        a.start();
    }

    /** Entree d'une vue : fondu et montee de 20dp, avec un ressort doux. */
    public static void enter(final View v, long delayMs) {
        if (!enabled()) return;
        v.setAlpha(0f);
        v.setTranslationY(dp(v, 20));
        Runnable go = () -> {
            v.animate().alpha(1f).setDuration(280).setInterpolator(new DecelerateInterpolator()).start();
            spring(v, DynamicAnimation.TRANSLATION_Y, 0f, 200f, 0.78f);
        };
        if (delayMs <= 0) v.post(go); else v.postDelayed(go, delayMs);
    }

    /** Entree en cascade des enfants visibles d'un conteneur (staggerChildren de Framer Motion). */
    public static void staggerChildren(ViewGroup parent, long stepMs) {
        int shown = 0;
        for (int i = 0; i < parent.getChildCount() && shown < 14; i++) {
            View child = parent.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            enter(child, 40 + shown * stepMs);
            shown++;
        }
    }

    /** Cherche le premier ScrollView de l'ecran et fait entrer ses blocs en cascade. */
    public static void enterScreen(View root) {
        if (root == null || !enabled()) return;
        ScrollView scroll = findScroll(root);
        if (scroll != null && scroll.getChildCount() == 1 && scroll.getChildAt(0) instanceof ViewGroup) {
            staggerChildren((ViewGroup) scroll.getChildAt(0), 55);
        }
    }

    private static ScrollView findScroll(View v) {
        if (v instanceof ScrollView) return (ScrollView) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                ScrollView s = findScroll(g.getChildAt(i));
                if (s != null) return s;
            }
        }
        return null;
    }

    /** Effet d'appui (whileTap) : la vue s'enfonce a 96 % puis revient avec un petit rebond. */
    @SuppressLint("ClickableViewAccessibility")
    public static void pressable(View v) {
        v.setOnTouchListener((view, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    spring(view, DynamicAnimation.SCALE_X, 0.96f, 1000f, 0.6f);
                    spring(view, DynamicAnimation.SCALE_Y, 0.96f, 1000f, 0.6f);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    spring(view, DynamicAnimation.SCALE_X, 1f, 500f, 0.45f);
                    spring(view, DynamicAnimation.SCALE_Y, 1f, 500f, 0.45f);
                    break;
                default:
                    break;
            }
            return false;   // le clic continue de fonctionner normalement
        });
    }

    /** Applique l'effet d'appui a tous les boutons de l'ecran, sauf ceux qui gerent deja leurs gestes (SOS). */
    public static void pressAll(View v) {
        if (v == null) return;
        if (v instanceof Button && v.getId() != R.id.btnSos && !"nomotion".equals(v.getTag())) {
            pressable(v);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) pressAll(g.getChildAt(i));
        }
    }

    /** Rebond d'apparition : la vue part a 82 % et se stabilise avec un ressort nerveux. */
    public static void pop(View v) {
        if (!enabled()) return;
        v.setScaleX(0.82f);
        v.setScaleY(0.82f);
        spring(v, DynamicAnimation.SCALE_X, 1f, 380f, 0.45f);
        spring(v, DynamicAnimation.SCALE_Y, 1f, 380f, 0.45f);
    }

    /** Apparition d'une bulle de chat : fondu, montee et leger agrandissement. */
    public static void popIn(View v) {
        if (!enabled()) return;
        v.setAlpha(0f);
        v.setTranslationY(dp(v, 18));
        v.setScaleX(0.92f);
        v.setScaleY(0.92f);
        v.animate().alpha(1f).setDuration(220).start();
        spring(v, DynamicAnimation.TRANSLATION_Y, 0f, 380f, 0.62f);
        spring(v, DynamicAnimation.SCALE_X, 1f, 380f, 0.62f);
        spring(v, DynamicAnimation.SCALE_Y, 1f, 380f, 0.62f);
    }

    /** Pulsation continue (alarme, SOS). Elle s'arrete d'elle-meme quand la vue quitte l'ecran. */
    public static ObjectAnimator pulse(final View v, float to, long durationMs) {
        if (!enabled()) return null;
        final ObjectAnimator a = ObjectAnimator.ofPropertyValuesHolder(v,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, to),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, to));
        a.setDuration(durationMs);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.setInterpolator(new AccelerateDecelerateInterpolator());
        a.start();
        stopWhenDetached(v, a);
        return a;
    }

    /** Petite secousse reguliere (sonnerie de reveil) : un balancement de 0,9 s puis une pause. */
    public static ObjectAnimator wiggle(final View v) {
        if (!enabled()) return null;
        final ObjectAnimator a = ObjectAnimator.ofFloat(v, View.ROTATION, 0f, -14f, 12f, -9f, 6f, -3f, 0f, 0f, 0f, 0f, 0f);
        a.setDuration(2800);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.start();
        stopWhenDetached(v, a);
        return a;
    }

    private static void stopWhenDetached(View v, final Animator a) {
        v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) { }

            @Override
            public void onViewDetachedFromWindow(View view) {
                a.cancel();
            }
        });
    }

    /** Fait defiler un nombre de 0 jusqu'a sa valeur (totaux de l'historique). */
    public static void countTo(final TextView tv, final float to, final int decimals) {
        final String fmt = "%." + decimals + "f";
        if (!enabled()) {
            tv.setText(String.format(Locale.FRANCE, fmt, to));
            return;
        }
        ValueAnimator a = ValueAnimator.ofFloat(0f, to);
        a.setDuration(900);
        a.setInterpolator(new DecelerateInterpolator(1.6f));
        a.addUpdateListener(anim -> tv.setText(String.format(Locale.FRANCE, fmt, (float) anim.getAnimatedValue())));
        a.start();
    }

    /** Anime le changement de mise en page d'un conteneur (propriete layout de Framer Motion). */
    public static void layoutChange(ViewGroup root) {
        if (!enabled()) return;
        Context c = root.getContext();
        AutoTransition t = new AutoTransition();
        t.setDuration(300);
        t.setInterpolator(AnimationUtils.loadInterpolator(c, android.R.interpolator.fast_out_slow_in));
        TransitionManager.beginDelayedTransition(root, t);
    }
}
