/*
 * Projet       : Viree
 * Fichier      : PlanAndDetailsTest.java
 * Description  : Tests de non-regression des ecrans Planifier et Detail d'une sortie apres le nouveau design.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.view.View;
import android.widget.GridLayout;

import androidx.test.core.app.ApplicationProvider;

import com.ridecrew.app.activity.PlanRideActivity;
import com.ridecrew.app.activity.RideDetailsActivity;
import com.ridecrew.app.util.Extras;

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
public class PlanAndDetailsTest {

    @Test
    public void planModeTilesStillSelectable() {
        PlanRideActivity a = Robolectric.buildActivity(PlanRideActivity.class).setup().get();
        GridLayout grid = a.findViewById(R.id.modeGrid);
        assertEquals(5, grid.getChildCount());
        grid.getChildAt(2).performClick();
        for (int i = 0; i < grid.getChildCount(); i++) {
            assertEquals("tuile " + i, i == 2, grid.getChildAt(i).isSelected());
        }
    }

    @Test
    public void detailsLeaderControls() {
        Intent i = new Intent(ApplicationProvider.getApplicationContext(), RideDetailsActivity.class).putExtra(Extras.RIDE_ID, 1);
        RideDetailsActivity a = Robolectric.buildActivity(RideDetailsActivity.class, i).setup().get();
        assertEquals(View.VISIBLE, a.findViewById(R.id.btnReschedule).getVisibility());
        assertEquals(View.VISIBLE, a.findViewById(R.id.btnStart).getVisibility());
    }

    @Test
    public void sectionTitlesUseEyebrowStyle() throws IOException {
        for (String layout : new String[]{"activity_ride_details.xml", "activity_plan_ride.xml"}) {
            String t = DesignRulesTest.text(new File(DesignRulesTest.main(), "res/layout/" + layout));
            assertFalse(layout + " utilise encore Text.Section17", t.contains("Text.Section17"));
            assertTrue(layout + " doit utiliser Text.Eyebrow", t.contains("Text.Eyebrow"));
        }
    }
}
