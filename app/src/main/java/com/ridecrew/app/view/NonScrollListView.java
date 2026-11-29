/*
 * Projet       : RideCrew
 * Fichier      : NonScrollListView.java
 * Description  : ListView qui prend toute sa hauteur, pour l'utiliser dans un ScrollView sans defilement imbrique.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ListView;

/** ListView sans defilement propre : sa hauteur suit le nombre de lignes. */
public class NonScrollListView extends ListView {
    public NonScrollListView(Context context) {
        super(context);
    }

    public NonScrollListView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public NonScrollListView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int expanded = MeasureSpec.makeMeasureSpec(Integer.MAX_VALUE >> 2, MeasureSpec.AT_MOST);
        super.onMeasure(widthMeasureSpec, expanded);
    }
}
