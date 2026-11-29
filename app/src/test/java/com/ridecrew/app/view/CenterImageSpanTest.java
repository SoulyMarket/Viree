/*
 * Projet       : Viree
 * Fichier      : CenterImageSpanTest.java
 * Description  : L'icone d'un titre ou d'un bouton est centree sur la hauteur visuelle du texte, pas sur la ligne entiere.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34)
public class CenterImageSpanTest {

    private static Paint smallPaint() {
        Paint p = new Paint();
        p.setTextSize(30f);
        return p;
    }

    private static CenterImageSpan span(int size) {
        ColorDrawable d = new ColorDrawable(0xFFFFFFFF);
        d.setBounds(0, 0, size, size);
        return new CenterImageSpan(d);
    }

    @Test
    public void lineMetricsLeaveRoomAboveAndBelowTheIconCenteredOnTheText() {
        Paint paint = smallPaint();
        Paint.FontMetricsInt base = paint.getFontMetricsInt();
        int center = (base.ascent + base.descent) / 2;
        Paint.FontMetricsInt fm = new Paint.FontMetricsInt();
        span(90).getSize(paint, "x", 0, 1, fm);
        assertTrue("assez de place au-dessus", fm.ascent <= center - 45);
        assertTrue("assez de place en dessous", fm.descent >= center + 45);
    }

    @Test
    public void iconIsCenteredOnTheTextNotOnTheLineBox() {
        Paint paint = smallPaint();
        Paint.FontMetricsInt base = paint.getFontMetricsInt();
        int center = (base.ascent + base.descent) / 2;
        final float[] translated = new float[2];
        Canvas canvas = new Canvas(android.graphics.Bitmap.createBitmap(200, 200, android.graphics.Bitmap.Config.ARGB_8888)) {
            @Override
            public void translate(float dx, float dy) {
                translated[0] = dx;
                translated[1] = dy;
                super.translate(dx, dy);
            }
        };
        int baseline = 100;
        span(40).draw(canvas, "x", 0, 1, 10f, 0, baseline, 150, paint);
        // Le haut de l'icone est a (centre du texte - moitie de l'icone) par rapport a la ligne de base.
        assertEquals(baseline + center - 20f, translated[1], 1.5f);
        assertEquals(10f, translated[0], 0.01f);
    }
}
