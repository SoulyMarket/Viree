/*
 * Projet       : Viree
 * Fichier      : MotionTest.java
 * Description  : Tests du mouvement facon iOS : appui discret, cascade limitee, aucun mouvement quand les animations sont coupees.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ridecrew.app.DesignRulesTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.IOException;
import java.time.Duration;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34)
public class MotionTest {

    @Before
    public void startWithNormalAnimations() throws Exception {
        setAnimationScale(1f);
        // Le gestionnaire d'animations des ressorts garde un Choreographer d'un test precedent : on le recree pour chaque test.
        java.lang.reflect.Field f = Class.forName("androidx.dynamicanimation.animation.AnimationHandler").getDeclaredField("sAnimatorHandler");
        f.setAccessible(true);
        ((ThreadLocal<?>) f.get(null)).remove();
    }

    @After
    public void restoreAnimations() throws Exception {
        setAnimationScale(1f);
    }

    private static void setAnimationScale(float scale) throws Exception {
        ValueAnimator.class.getMethod("setDurationScale", float.class).invoke(null, scale);
    }

    private static MotionEvent touch(int action) {
        long t = SystemClock.uptimeMillis();
        return MotionEvent.obtain(t, t, action, 5f, 5f, 0);
    }

    /** Fait avancer l'horloge image par image (16 ms), comme le ferait l'ecran, pour que le ressort soit rejoue de facon fiable. */
    private static void frames(int count) {
        for (int i = 0; i < count; i++) Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(Duration.ofMillis(16));
    }

    @Test
    public void pressScaleIsSubtle() {
        assertEquals(0.97f, Motion.PRESS_SCALE, 0.0001f);
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        Button b = new Button(a);
        a.setContentView(b);
        Motion.pressable(b);
        b.dispatchTouchEvent(touch(MotionEvent.ACTION_DOWN));
        frames(60);
        assertEquals(0.97f, b.getScaleX(), 0.01f);
        assertTrue("jamais en dessous de 0,96", b.getScaleX() >= 0.96f);
        b.dispatchTouchEvent(touch(MotionEvent.ACTION_UP));
        frames(80);
        assertEquals(1f, b.getScaleX(), 0.01f);
    }

    @Test
    public void staggerNeverAnimatesMoreThanEightChildren() {
        assertEquals(8, Motion.MAX_STAGGER);
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout parent = new LinearLayout(a);
        for (int i = 0; i < 12; i++) parent.addView(new TextView(a));
        Motion.staggerChildren(parent, Motion.ENTER_STEP_MS);
        int hidden = 0;
        for (int i = 0; i < parent.getChildCount(); i++) if (parent.getChildAt(i).getAlpha() == 0f) hidden++;
        assertEquals(8, hidden);
    }

    @Test
    public void nothingAnimatesWhenAnimatorsDisabled() throws Exception {
        setAnimationScale(0f);
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        View v = new View(a);
        a.setContentView(v);
        Motion.enter(v, 0);
        Motion.pop(v);
        Motion.popIn(v);
        assertEquals(1f, v.getAlpha(), 0f);
        assertEquals(1f, v.getScaleX(), 0f);
        assertEquals(0f, v.getTranslationY(), 0f);
    }

    @Test
    public void noOvershootInterpolatorsInAnimXml() throws IOException {
        for (File f : DesignRulesTest.files(new File(DesignRulesTest.main(), "res/anim"), ".xml")) {
            assertTrue(f.getName() + " ne doit pas rebondir", !DesignRulesTest.text(f).contains("overshoot"));
        }
    }
}
