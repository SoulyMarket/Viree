/*
 * Projet       : RideCrew
 * Fichier      : CountdownRingView.java
 * Description  : Anneau de compte a rebours : un arc blanc de 10dp qui se vide en continu pendant la duree choisie.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.ridecrew.app.R;

/** Anneau de l'ecran de crash : le contour clair se vide progressivement, de facon fluide (pas par saut d'une seconde). */
public class CountdownRingView extends View {
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final float stroke;
    private float progress = 1f;
    private ValueAnimator animator;

    public CountdownRingView(Context context) {
        this(context, null);
    }

    public CountdownRingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        stroke = 10f * getResources().getDisplayMetrics().density;
        int white = ContextCompat.getColor(context, R.color.on_primary);
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeWidth(stroke);
        track.setColor(white);
        track.setAlpha(60);
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeWidth(stroke);
        arc.setStrokeCap(Paint.Cap.ROUND);
        arc.setColor(white);
    }

    /** Vide l'anneau de 100 % a 0 % sur la duree donnee. */
    public void start(long durationMs) {
        stop();
        animator = ValueAnimator.ofFloat(1f, 0f);
        animator.setDuration(durationMs);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    public void stop() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float inset = stroke / 2f;
        oval.set(inset, inset, getWidth() - inset, getHeight() - inset);
        canvas.drawOval(oval, track);
        canvas.drawArc(oval, -90f, 360f * progress, false, arc);
    }
}
