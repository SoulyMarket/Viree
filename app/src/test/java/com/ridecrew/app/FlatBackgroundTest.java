/*
 * Projet       : Viree
 * Fichier      : FlatBackgroundTest.java
 * Description  : Verifie que les fonds d'ecran sont des aplats (aucun degrade) et que les couleurs de fond sont celles du design.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;

import androidx.test.core.app.ApplicationProvider;

import com.ridecrew.app.view.GradientBackground;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class FlatBackgroundTest {

    private int colorOf(int kind) {
        Drawable d = GradientBackground.create(ApplicationProvider.getApplicationContext(), kind);
        assertTrue("Le fond doit etre un aplat, pas " + d.getClass().getSimpleName(), d instanceof ColorDrawable);
        return ((ColorDrawable) d).getColor();
    }

    @Test public void defaultBackgroundIsFlatPage() { assertEquals(Color.parseColor("#0A0708"), colorOf(GradientBackground.DEFAULT)); }
    @Test public void alarmBackgroundIsFlatTint() { assertEquals(Color.parseColor("#12060A"), colorOf(GradientBackground.ALARM)); }
    @Test public void crashBackgroundIsFlatTint() { assertEquals(Color.parseColor("#1A060B"), colorOf(GradientBackground.CRASH)); }
}
