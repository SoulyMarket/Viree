/*
 * Projet       : RideCrew
 * Fichier      : GradientBackground.java
 * Description  : Fabrique de degrades plein ecran : 160 degres (par defaut), vertical alarme et vertical crash.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import android.content.Context;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.PaintDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RectShape;

import androidx.core.content.ContextCompat;

import com.ridecrew.app.R;

/**
 * Cree les fonds d'ecran en degrade. Le degrade par defaut reproduit exactement le CSS
 * {@code linear-gradient(160deg, #2B0B13 0%, #12080A 45%, #050405 100%)} quelle que soit la taille de l'ecran.
 */
public final class GradientBackground {
    public static final int DEFAULT = 0;
    public static final int ALARM = 1;
    public static final int CRASH = 2;

    private GradientBackground() { }

    public static Drawable create(Context context, int kind) {
        final int[] colors;
        final float[] positions;
        final float angle;
        switch (kind) {
            case ALARM:
                colors = new int[]{c(context, R.color.alarm_top), c(context, R.color.alarm_mid), c(context, R.color.bg_end)};
                positions = new float[]{0f, 0.45f, 1f};
                angle = 180f;
                break;
            case CRASH:
                colors = new int[]{c(context, R.color.crash_top), c(context, R.color.crash_mid), c(context, R.color.bg_end)};
                positions = new float[]{0f, 0.55f, 1f};
                angle = 180f;
                break;
            default:
                colors = new int[]{c(context, R.color.bg_start), c(context, R.color.bg_mid), c(context, R.color.bg_end)};
                positions = new float[]{0f, 0.45f, 1f};
                angle = 160f;
                break;
        }
        PaintDrawable drawable = new PaintDrawable();
        drawable.setShape(new RectShape());
        drawable.setShaderFactory(new ShapeDrawable.ShaderFactory() {
            @Override
            public Shader resize(int width, int height) {
                double a = Math.toRadians(angle);
                float dx = (float) Math.sin(a);
                float dy = (float) -Math.cos(a);
                float length = Math.abs(width * dx) + Math.abs(height * dy);
                float cx = width / 2f;
                float cy = height / 2f;
                return new LinearGradient(cx - dx * length / 2f, cy - dy * length / 2f,
                        cx + dx * length / 2f, cy + dy * length / 2f, colors, positions, Shader.TileMode.CLAMP);
            }
        });
        return drawable;
    }

    private static int c(Context context, int res) {
        return ContextCompat.getColor(context, res);
    }
}
