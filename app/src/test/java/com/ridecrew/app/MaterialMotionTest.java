/*
 * Projet       : Viree
 * Fichier      : MaterialMotionTest.java
 * Description  : Transitions Material entre ecrans : axe X (push), axe Y (alarme, crash), coupees si les animations sont desactivees.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.transition.Transition;

import androidx.test.core.app.ApplicationProvider;

import com.google.android.material.transition.platform.MaterialSharedAxis;
import com.ridecrew.app.activity.AlarmActivity;
import com.ridecrew.app.activity.HomeActivity;
import com.ridecrew.app.util.Extras;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.IOException;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34)
public class MaterialMotionTest {

    @After
    public void restoreAnimations() throws Exception {
        ValueAnimator.class.getMethod("setDurationScale", float.class).invoke(null, 1f);
    }

    private static void axis(Transition t, int expectedAxis, boolean expectedForward) {
        assertTrue("MaterialSharedAxis attendu, pas " + t, t instanceof MaterialSharedAxis);
        MaterialSharedAxis m = (MaterialSharedAxis) t;
        assertEquals(expectedAxis, m.getAxis());
    }

    @Test
    public void normalScreensPushOnTheXAxis() {
        HomeActivity a = Robolectric.buildActivity(HomeActivity.class).setup().get();
        axis(a.getWindow().getEnterTransition(), MaterialSharedAxis.X, true);
        axis(a.getWindow().getExitTransition(), MaterialSharedAxis.X, true);
        axis(a.getWindow().getReturnTransition(), MaterialSharedAxis.X, false);
        axis(a.getWindow().getReenterTransition(), MaterialSharedAxis.X, false);
    }

    @Test
    public void alarmRisesOnTheYAxis() {
        Intent i = new Intent(ApplicationProvider.getApplicationContext(), AlarmActivity.class).putExtra(Extras.RIDE_ID, 1);
        AlarmActivity a = Robolectric.buildActivity(AlarmActivity.class, i).setup().get();
        axis(a.getWindow().getEnterTransition(), MaterialSharedAxis.Y, true);
    }

    @Test
    public void noTransitionsWhenAnimationsAreDisabled() throws Exception {
        // Comme dans les reglages Android (Options developpeur > Echelle de duree des animations = desactivee).
        ValueAnimator.class.getMethod("setDurationScale", float.class).invoke(null, 0f);
        HomeActivity a = Robolectric.buildActivity(HomeActivity.class).setup().get();
        assertNull(a.getWindow().getEnterTransition());
        assertNull(a.getWindow().getExitTransition());
    }

    @Test
    public void entranceStaggerAndListAnimationsAreGone() throws IOException {
        String base = DesignRulesTest.text(new File(DesignRulesTest.main(), "java/com/ridecrew/app/activity/BaseActivity.java"));
        assertTrue("BaseActivity ne doit plus lancer l'entree en cascade", !base.contains("Motion.enterScreen"));
        for (File f : DesignRulesTest.files(new File(DesignRulesTest.main(), "res/layout"), ".xml")) {
            assertTrue(f.getName() + " : plus d'animation de liste", !DesignRulesTest.text(f).contains("layoutAnimation"));
        }
    }

    @Test
    public void tabSwitchUsesFadeInsteadOfPush() throws IOException {
        String nav = DesignRulesTest.text(new File(DesignRulesTest.main(), "java/com/ridecrew/app/util/BottomNav.java"));
        assertTrue(nav.contains("makeCustomAnimation"));
        assertTrue(!nav.contains("overridePendingTransition"));
        assertNotNull(nav);
    }
}
