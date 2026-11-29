/*
 * Projet       : RideCrew
 * Fichier      : CenterImageSpan.java
 * Description  : Image placee dans un texte et centree verticalement sur la ligne (icone devant le libelle d'un bouton).
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.style.ImageSpan;

import androidx.annotation.NonNull;

/** ImageSpan dont l'image est centree sur la hauteur de la ligne, quelle que soit la police. */
public class CenterImageSpan extends ImageSpan {
    public CenterImageSpan(Drawable drawable) {
        super(drawable, ALIGN_BOTTOM);
    }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, @NonNull Paint paint) {
        Drawable d = getDrawable();
        canvas.save();
        float translateY = top + (bottom - top - d.getBounds().height()) / 2f;
        canvas.translate(x, translateY);
        d.draw(canvas);
        canvas.restore();
    }
}
