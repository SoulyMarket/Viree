/*
 * Projet       : Viree
 * Fichier      : PolishTest.java
 * Description  : Finitions visuelles relevees sur les apercus : carte opaque sur la carte, cartes arrondies, barres de defilement, centrage.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.LinearLayout;

import androidx.test.core.app.ApplicationProvider;

import com.ridecrew.app.activity.AuthActivity;
import com.ridecrew.app.activity.PreRideCheckActivity;
import com.ridecrew.app.view.RideMapView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34)
public class PolishTest {

    private static String layout(String name) throws IOException {
        return DesignRulesTest.text(new File(DesignRulesTest.main(), "res/layout/" + name));
    }

    @Test
    public void mapCardIsMoreOpaqueThanPlainGlass() throws IOException {
        assertTrue("la carte de l'onglet Carte doit etre quasi opaque", layout("activity_map.xml").contains("@drawable/bg_glass_dark"));
        String dark = DesignRulesTest.text(new File(DesignRulesTest.main(), "res/drawable/bg_glass_dark.xml"));
        assertTrue(dark.contains("@color/glass_dark_fill"));
    }

    @Test
    public void mapScreenHasNoSeamBetweenBarsAndMap() throws IOException {
        assertTrue(layout("activity_map.xml").contains("android:background=\"@color/map_bg\""));
    }

    @Test
    public void listsHideTheirScrollbarToo() throws IOException {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("<ListView\\b([^>]*)>", java.util.regex.Pattern.DOTALL);
        List<String> offenders = new ArrayList<>();
        for (File f : DesignRulesTest.files(new File(DesignRulesTest.main(), "res/layout"), ".xml")) {
            java.util.regex.Matcher m = p.matcher(DesignRulesTest.text(f));
            while (m.find()) if (!m.group(1).contains("android:scrollbars=\"none\"")) offenders.add(f.getName());
        }
        assertEquals("ListView avec barre visible : " + offenders, 0, offenders.size());
    }

    @Test
    public void shortRowsUseTheSmallerCornerRadius() throws IOException {
        String row = DesignRulesTest.text(new File(DesignRulesTest.main(), "res/drawable/bg_row.xml"));
        assertTrue(row.contains("@dimen/radius_card_small"));
        for (String item : new String[]{"item_ride.xml", "item_member.xml", "item_contact.xml", "item_friend.xml", "item_permission.xml", "item_setting_toggle.xml"}) {
            assertTrue(item + " doit utiliser bg_row", layout(item).contains("@drawable/bg_row"));
        }
    }

    @Test
    public void mapsAreRoundedByTheirOwnOutline() throws IOException {
        for (String f : new String[]{"activity_ride_details.xml", "activity_plan_ride.xml", "activity_route_preview.xml"}) {
            assertTrue(f + " : carte arrondie", layout(f).contains("app:cornerRadius="));
        }
    }

    @Test
    public void rideMapViewClipsToItsRoundedOutline() {
        AttributeSet attrs = Robolectric.buildAttributeSet().addAttribute(R.attr.cornerRadius, "16dp").build();
        RideMapView map = new RideMapView(ApplicationProvider.getApplicationContext(), attrs);
        assertTrue(map.getClipToOutline());
        assertNotNull(map.getOutlineProvider());
        assertTrue(!new RideMapView(ApplicationProvider.getApplicationContext()).getClipToOutline());
    }

    @Test
    public void preRideCrashHintDoesNotRepeatTheTitle() {
        PreRideCheckActivity a = Robolectric.buildActivity(PreRideCheckActivity.class,
                new android.content.Intent(ApplicationProvider.getApplicationContext(), PreRideCheckActivity.class)
                        .putExtra(com.ridecrew.app.util.Extras.RIDE_ID, 1)).setup().get();
        String title = a.getString(R.string.pre_crash);
        assertTrue(!a.getString(R.string.pre_crash_on).contains(title));
        assertTrue(!a.getString(R.string.pre_crash_off).contains(title));
    }

    @Test
    public void loginContentIsCenteredVertically() {
        AuthActivity a = Robolectric.buildActivity(AuthActivity.class).setup().get();
        LinearLayout content = a.findViewById(R.id.authContent);
        assertEquals(Gravity.CENTER_VERTICAL, content.getGravity() & Gravity.VERTICAL_GRAVITY_MASK);
    }
}
