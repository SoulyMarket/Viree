/*
 * Projet       : Viree
 * Fichier      : EditorialScreensTest.java
 * Description  : Tests des ecrans refaits en style editorial : accueil (titre, hero) et connexion (grand titre, bascule).
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.view.View;
import android.widget.TextView;

import com.ridecrew.app.activity.AuthActivity;
import com.ridecrew.app.activity.HomeActivity;
import com.ridecrew.app.data.FakeData;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34)
public class EditorialScreensTest {

    @Test
    public void homeShowsGreetingAndHero() {
        HomeActivity a = Robolectric.buildActivity(HomeActivity.class).setup().get();
        TextView greeting = a.findViewById(R.id.homeGreeting);
        TextView subtitle = a.findViewById(R.id.homeSubtitle);
        assertTrue(greeting.getText().length() > 0);
        assertTrue(subtitle.getText().length() > 0);
        assertEquals(FakeData.nextRide().title, ((TextView) a.findViewById(R.id.nextTitle)).getText().toString());
        assertEquals(View.VISIBLE, a.findViewById(R.id.routeArt).getVisibility());
    }

    @Test
    public void authTitleUsesDisplayStyle() {
        AuthActivity a = Robolectric.buildActivity(AuthActivity.class).setup().get();
        TextView title = a.findViewById(R.id.authTitle);
        float sp = title.getTextSize() / a.getResources().getDisplayMetrics().scaledDensity;
        assertTrue("titre trop petit : " + sp + "sp", sp >= 30f);
        assertEquals(a.getString(R.string.auth_title_login), title.getText().toString());
    }

    @Test
    public void authStillSwitchesMode() {
        AuthActivity a = Robolectric.buildActivity(AuthActivity.class).setup().get();
        a.findViewById(R.id.authSwitch).performClick();
        assertEquals(View.VISIBLE, a.findViewById(R.id.signupFields).getVisibility());
        assertEquals(a.getString(R.string.auth_title_signup), ((TextView) a.findViewById(R.id.authTitle)).getText().toString());
    }
}
