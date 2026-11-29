/*
 * Projet       : Viree
 * Fichier      : CenterImageSpan.java
 * Description  : ImageSpan dont l'icone est centree sur la hauteur visuelle du texte voisin (et non sur toute la ligne).
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.style.ImageSpan;

import androidx.annotation.NonNull;

/**
 * Une icone plus grande que le texte agrandit la ligne. Avec ALIGN_BOTTOM l'icone etait centree sur la ligne entiere,
 * donc plus haut que le texte pose sur la ligne de base. Ici le centre de l'icone est le milieu entre le haut et le bas
 * des lettres, et la ligne est agrandie de facon symetrique autour de ce centre.
 */
public class CenterImageSpan extends ImageSpan {
    public CenterImageSpan(Drawable drawable) {
        super(drawable, ALIGN_BOTTOM);
    }

    /** Milieu visuel du texte par rapport a la ligne de base (negatif : au-dessus de la ligne de base). */
    private static int textCenter(Paint paint) {
        Paint.FontMetricsInt m = paint.getFontMetricsInt();
        return (m.ascent + m.descent) / 2;
    }

    @Override
    public int getSize(@NonNull Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
        Drawable d = getDrawable();
        int height = d.getBounds().height();
        if (fm != null) {
            Paint.FontMetricsInt m = paint.getFontMetricsInt();
            int center = textCenter(paint);
            fm.ascent = Math.min(m.ascent, center - height / 2);
            fm.descent = Math.max(m.descent, center + (height - height / 2));
            fm.top = fm.ascent;
            fm.bottom = fm.descent;
        }
        return d.getBounds().right;
    }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, @NonNull Paint paint) {
        Drawable d = getDrawable();
        canvas.save();
        canvas.translate(x, y + textCenter(paint) - d.getBounds().height() / 2f);
        d.draw(canvas);
        canvas.restore();
    }
}
