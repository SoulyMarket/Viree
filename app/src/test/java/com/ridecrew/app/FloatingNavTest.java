/*
 * Projet       : Viree
 * Fichier      : FloatingNavTest.java
 * Description  : Barre du bas flottante en verre : icones seules mais accessibles, marges, et tenue avec une police agrandie.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.ridecrew.app.activity.HomeActivity;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34)
public class FloatingNavTest {

    private HomeActivity openHome() {
        return Robolectric.buildActivity(HomeActivity.class).setup().visible().get();
    }

    @Test
    public void bottomNavKeepsContentDescriptionsAndHidesLabels() {
        HomeActivity a = openHome();
        int[] items = {R.id.navRides, R.id.navChats, R.id.navMap, R.id.navProfile};
        int[] labels = {R.id.navRidesLabel, R.id.navChatsLabel, R.id.navMapLabel, R.id.navProfileLabel};
        for (int i = 0; i < items.length; i++) {
            CharSequence d = a.findViewById(items[i]).getContentDescription();
            assertTrue("description manquante pour l'onglet " + i, d != null && d.length() > 0);
            assertEquals(View.GONE, a.findViewById(labels[i]).getVisibility());
        }
    }

    @Test
    public void bottomNavFloatsWithMarginsAndFixedHeight() {
        HomeActivity a = openHome();
        View nav = a.findViewById(R.id.bottomNav);
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) nav.getLayoutParams();
        int margin = a.getResources().getDimensionPixelSize(R.dimen.nav_margin);
        assertEquals(margin, lp.leftMargin);
        assertEquals(margin, lp.rightMargin);
        assertTrue("marge basse", lp.bottomMargin >= margin);
        assertEquals(a.getResources().getDimensionPixelSize(R.dimen.nav_height), lp.height);
    }

    @Test
    public void bottomNavFitsAtLargeFontScale() {
        RuntimeEnvironment.setFontScale(2.0f);
        HomeActivity a = openHome();
        View nav = a.findViewById(R.id.bottomNav);
        View parent = (View) nav.getParent();
        int margin = a.getResources().getDimensionPixelSize(R.dimen.nav_margin);
        assertTrue(nav.getWidth() > 0);
        assertTrue("la barre ne depasse pas l'ecran", nav.getWidth() <= parent.getWidth() - 2 * margin);
        assertFalse("pas d'etiquette visible", ((TextView) a.findViewById(R.id.navRidesLabel)).getVisibility() == View.VISIBLE);
    }
}
