/*
 * Projet       : Viree
 * Fichier      : ImmersiveScreensTest.java
 * Description  : Tests des ecrans plein ecran refaits (Alarme, Crash, Sortie en cours) : composants presents, titres editoriaux.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;

import com.ridecrew.app.activity.AlarmActivity;
import com.ridecrew.app.activity.CrashActivity;
import com.ridecrew.app.activity.LiveRideActivity;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.view.CountdownRingView;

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
public class ImmersiveScreensTest {

    private Intent ride(Class<?> type) {
        return new Intent(ApplicationProvider.getApplicationContext(), type).putExtra(Extras.RIDE_ID, 1);
    }

    @Test
    public void alarmHasSlideAndEditorialTitle() {
        AlarmActivity a = Robolectric.buildActivity(AlarmActivity.class, ride(AlarmActivity.class)).setup().get();
        assertNotNull(a.findViewById(R.id.slideConfirm));
        assertTrue("titre editorial (lettres serrees)", ((TextView) a.findViewById(R.id.alarmTitle)).getLetterSpacing() < 0f);
    }

    @Test
    public void crashHasCountdownAndEditorialTitle() {
        CrashActivity a = Robolectric.buildActivity(CrashActivity.class, ride(CrashActivity.class)).setup().get();
        assertNotNull(a.findViewById(R.id.crashSeconds));
        assertTrue(((TextView) a.findViewById(R.id.crashTitle)).getLetterSpacing() < 0f);
    }

    @Test
    public void liveRideHasStatsAndEditorialBanner() {
        LiveRideActivity a = Robolectric.buildActivity(LiveRideActivity.class, ride(LiveRideActivity.class)).setup().get();
        assertNotNull(a.findViewById(R.id.statSpeed));
        assertTrue(((TextView) a.findViewById(R.id.bannerInstruction)).getLetterSpacing() < 0f);
    }

    @Test
    public void crashRingCanStartAndStopRepeatedly() {
        CountdownRingView ring = new CountdownRingView(ApplicationProvider.getApplicationContext());
        ring.start(1000);
        ring.stop();
        ring.stop();
        ring.start(500);
        ring.stop();
        assertEquals(CountdownRingView.class, ring.getClass());
    }

    @Test
    public void alarmHasNoWiggle() throws IOException {
        File f = new File(DesignRulesTest.main(), "java/com/ridecrew/app/activity/AlarmActivity.java");
        assertTrue(!DesignRulesTest.text(f).contains("Motion.wiggle"));
    }
}
