/*
 * Projet       : Viree
 * Fichier      : NavBubbleTest.java
 * Description  : Bulle de selection de la barre du bas : elle glisse de l'ancien onglet vers le nouveau, et saute si les animations sont coupees.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.view.View;

import androidx.test.core.app.ApplicationProvider;

import com.ridecrew.app.activity.ChatsActivity;
import com.ridecrew.app.activity.HomeActivity;
import com.ridecrew.app.activity.MapActivity;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;

import org.junit.After;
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
public class NavBubbleTest {

    private static final int[] ITEMS = {R.id.navRides, R.id.navChats, R.id.navMap, R.id.navProfile};

    @After
    public void restoreAnimations() throws Exception {
        ValueAnimator.class.getMethod("setDurationScale", float.class).invoke(null, 1f);
    }

    private static void frames(int count) {
        for (int i = 0; i < count; i++) Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(Duration.ofMillis(16));
    }

    private static final int[] ICONS = {R.id.navRidesIcon, R.id.navChatsIcon, R.id.navMapIcon, R.id.navProfileIcon};

    /** Abscisse du centre de l icone de l onglet, dans le repere de la barre. */
    private static float iconCenter(android.app.Activity a, int tab) {
        View item = a.findViewById(ITEMS[tab]);
        View icon = a.findViewById(ICONS[tab]);
        return a.findViewById(R.id.navItems).getLeft() + item.getLeft() + icon.getLeft() + icon.getWidth() / 2f;
    }

    /** Translation que doit avoir la bulle pour que son centre soit exactement sur l icone. */
    private static float xFor(android.app.Activity a, int tab) {
        View bubble = a.findViewById(R.id.navBubble);
        return iconCenter(a, tab) - bubble.getWidth() / 2f - bubble.getLeft();
    }

    private HomeActivity home(Integer from) {
        Intent i = new Intent(ApplicationProvider.getApplicationContext(), HomeActivity.class);
        if (from != null) i.putExtra(Extras.NAV_FROM, from);
        return Robolectric.buildActivity(HomeActivity.class, i).setup().visible().get();
    }

    @Test
    public void bubbleSitsOnSelectedTabWhenOpenedDirectly() {
        HomeActivity a = home(null);
        assertNotNull(a.findViewById(R.id.navBubble));
        assertTrue(a.findViewById(R.id.navBubble).getWidth() > 0);
        assertEquals(xFor(a, BottomNav.RIDES), a.findViewById(R.id.navBubble).getTranslationX(), 1f);
    }

    @Test
    public void bubbleIsCenteredOnTheIconOfEveryTab() {
        Class<?>[] screens = {HomeActivity.class, ChatsActivity.class, MapActivity.class, com.ridecrew.app.activity.ProfileActivity.class};
        for (int tab = 0; tab < screens.length; tab++) {
            android.app.Activity a = (android.app.Activity) Robolectric.buildActivity((Class<? extends android.app.Activity>) screens[tab],
                    new Intent(ApplicationProvider.getApplicationContext(), screens[tab])).setup().visible().get();
            View bubble = a.findViewById(R.id.navBubble);
            View nav = a.findViewById(R.id.bottomNav);
            float bubbleCenter = bubble.getLeft() + bubble.getTranslationX() + bubble.getWidth() / 2f;
            assertEquals("bulle centree sur l icone " + tab, iconCenter(a, tab), bubbleCenter, 0.6f);
            assertTrue("la bulle reste dans la barre", bubbleCenter - bubble.getWidth() / 2f >= 0 && bubbleCenter + bubble.getWidth() / 2f <= nav.getWidth());
        }
    }

    @Test
    public void barIsSymmetricalAroundItsCenter() {
        HomeActivity a = home(null);
        float first = iconCenter(a, 0);
        float last = iconCenter(a, 3);
        float width = a.findViewById(R.id.bottomNav).getWidth();
        assertEquals("marges egales a gauche et a droite", first, width - last, 1f);
    }

    @Test
    public void bubbleStartsOnPreviousTabThenSlidesToSelected() {
        HomeActivity a = home(BottomNav.PROFILE);
        View bubble = a.findViewById(R.id.navBubble);
        // Le glissement est lance depuis l onglet precedent : un animateur est attache a la bulle.
        assertTrue("glissement lance", bubble.getTag(R.id.navBubble) instanceof android.animation.ObjectAnimator);
        assertEquals(280, ((android.animation.ObjectAnimator) bubble.getTag(R.id.navBubble)).getDuration());
        frames(40);
        assertEquals("arrivee sur l'onglet actif", xFor(a, BottomNav.RIDES), bubble.getTranslationX(), 1f);
    }

    @Test
    public void bubbleJumpsWhenAnimationsAreDisabled() throws Exception {
        ValueAnimator.class.getMethod("setDurationScale", float.class).invoke(null, 0f);
        HomeActivity a = home(BottomNav.PROFILE);
        assertEquals(xFor(a, BottomNav.RIDES), a.findViewById(R.id.navBubble).getTranslationX(), 1f);
    }

    @Test
    public void tappingATabPassesTheCurrentTabToTheNextScreen() {
        HomeActivity a = home(null);
        a.findViewById(R.id.navChats).performClick();
        Intent next = Shadows.shadowOf(a).getNextStartedActivity();
        assertEquals(ChatsActivity.class.getName(), next.getComponent().getClassName());
        assertEquals(BottomNav.RIDES, next.getIntExtra(Extras.NAV_FROM, -1));
    }

    @Test
    public void mapTabAlsoShowsTheBubbleOnItsOwnIcon() {
        Intent i = new Intent(ApplicationProvider.getApplicationContext(), MapActivity.class).putExtra(Extras.NAV_FROM, BottomNav.CHATS);
        MapActivity a = Robolectric.buildActivity(MapActivity.class, i).setup().visible().get();
        frames(40);
        assertEquals(xFor(a, BottomNav.MAP), a.findViewById(R.id.navBubble).getTranslationX(), 1f);
    }

    @Test
    public void routeLineDecorIsGone() throws IOException {
        for (String f : new String[]{"activity_home.xml", "activity_auth.xml"}) {
            String t = DesignRulesTest.text(new File(DesignRulesTest.main(), "res/layout/" + f));
            assertTrue(f + " ne doit plus avoir de trait de route", !t.contains("routeArt") && !t.contains("bg_route_line"));
        }
        assertTrue(!new File(DesignRulesTest.main(), "res/drawable/bg_route_line.xml").exists());
    }
}
