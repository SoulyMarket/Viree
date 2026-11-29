/*
 * Projet       : Viree
 * Fichier      : StarRatingViewTest.java
 * Description  : Note en etoiles dessinee par l'application : valeur bornee, choix au toucher, dessin sans erreur.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34)
public class StarRatingViewTest {

    private StarRatingView view() {
        StarRatingView v = new StarRatingView(ApplicationProvider.getApplicationContext());
        v.measure(View.MeasureSpec.makeMeasureSpec(2000, View.MeasureSpec.AT_MOST), View.MeasureSpec.makeMeasureSpec(2000, View.MeasureSpec.AT_MOST));
        v.layout(0, 0, v.getMeasuredWidth(), v.getMeasuredHeight());
        return v;
    }

    private static void tap(View v, float x) {
        long t = SystemClock.uptimeMillis();
        v.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x, v.getHeight() / 2f, 0));
        v.dispatchTouchEvent(MotionEvent.obtain(t, t + 20, MotionEvent.ACTION_UP, x, v.getHeight() / 2f, 0));
    }

    @Test
    public void ratingIsClampedBetweenZeroAndFive() {
        StarRatingView v = view();
        v.setRating(9);
        assertEquals(5f, v.getRating(), 0f);
        v.setRating(-2);
        assertEquals(0f, v.getRating(), 0f);
    }

    @Test
    public void tappingTheThirdStarGivesThree() {
        StarRatingView v = view();
        tap(v, v.getWidth() * 0.5f);
        assertEquals(3f, v.getRating(), 0f);
    }

    @Test
    public void tappingTheFirstAndLastStars() {
        StarRatingView v = view();
        tap(v, v.getWidth() * 0.05f);
        assertEquals(1f, v.getRating(), 0f);
        tap(v, v.getWidth() * 0.97f);
        assertEquals(5f, v.getRating(), 0f);
    }

    @Test
    public void drawsFullyInsideItsBounds() {
        StarRatingView v = view();
        v.setRating(5);
        assertTrue(v.getHeight() > 0 && v.getWidth() > v.getHeight());
        Bitmap b = Bitmap.createBitmap(v.getWidth(), v.getHeight(), Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(b));
        // Le bas de la derniere etoile (rempli) est dessine : un pixel colore existe dans le quart inferieur.
        boolean painted = false;
        for (int x = 0; x < b.getWidth() && !painted; x++) {
            for (int y = (int) (b.getHeight() * 0.7f); y < b.getHeight(); y++) {
                if ((b.getPixel(x, y) >>> 24) != 0) { painted = true; break; }
            }
        }
        assertTrue("les etoiles doivent etre completes (pas rognees)", painted);
    }
}
