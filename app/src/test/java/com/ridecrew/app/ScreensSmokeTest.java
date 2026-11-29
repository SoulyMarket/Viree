/*
 * Projet       : RideCrew
 * Fichier      : ScreensSmokeTest.java
 * Description  : Tests de fumee Robolectric : chaque ecran doit s'ouvrir sans exception, y compris le parcours d'inscription.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertNotNull;

import android.app.Activity;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;

import androidx.test.core.app.ApplicationProvider;

import com.ridecrew.app.activity.AlarmActivity;
import com.ridecrew.app.activity.AuthActivity;
import com.ridecrew.app.activity.ChatActivity;
import com.ridecrew.app.activity.ChatsActivity;
import com.ridecrew.app.activity.CrashActivity;
import com.ridecrew.app.activity.EmergencyContactsActivity;
import com.ridecrew.app.activity.FriendsActivity;
import com.ridecrew.app.activity.HistoryActivity;
import com.ridecrew.app.activity.HomeActivity;
import com.ridecrew.app.activity.LiveRideActivity;
import com.ridecrew.app.activity.MapActivity;
import com.ridecrew.app.activity.PermissionsActivity;
import com.ridecrew.app.activity.PlanRideActivity;
import com.ridecrew.app.activity.PreRideCheckActivity;
import com.ridecrew.app.activity.ProfileActivity;
import com.ridecrew.app.activity.RideDetailsActivity;
import com.ridecrew.app.activity.RoutePreviewActivity;
import com.ridecrew.app.activity.SettingsActivity;
import com.ridecrew.app.util.Extras;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

/** Ouvre chaque activite avec les memes extras que la navigation reelle. Une exception ici = un plantage sur le telephone. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34)
public class ScreensSmokeTest {

    private <T extends Activity> T open(Class<T> type, Intent intent) {
        Intent i = intent != null ? intent : new Intent(ApplicationProvider.getApplicationContext(), type);
        T activity = Robolectric.buildActivity(type, i).setup().get();
        assertNotNull(activity);
        return activity;
    }

    private Intent ride(Class<?> type, int id) {
        return new Intent(ApplicationProvider.getApplicationContext(), type).putExtra(Extras.RIDE_ID, id);
    }

    private Intent onboarding(Class<?> type) {
        return new Intent(ApplicationProvider.getApplicationContext(), type).putExtra(Extras.ONBOARDING, true);
    }

    @Test public void auth_login() { open(AuthActivity.class, null); }

    @Test public void auth_signup_then_continue_opens_contacts() {
        AuthActivity a = open(AuthActivity.class, null);
        a.findViewById(R.id.authSwitch).performClick();
        ((EditText) a.findViewById(R.id.inputName)).setText("Test Rider");
        ((EditText) a.findViewById(R.id.inputUsername)).setText("test_rider");
        ((EditText) a.findViewById(R.id.inputPhone)).setText("+212 612345678");
        ((EditText) a.findViewById(R.id.inputEmail)).setText("test@example.com");
        ((EditText) a.findViewById(R.id.inputPassword)).setText("password123");
        ((Button) a.findViewById(R.id.authSubmit)).performClick();
        Intent next = org.robolectric.Shadows.shadowOf(a).getNextStartedActivity();
        assertNotNull(next);
        // L'ecran suivant doit s'ouvrir avec les extras du parcours d'inscription.
        Robolectric.buildActivity(EmergencyContactsActivity.class, next).setup();
    }

    @Test public void contacts_onboarding() { open(EmergencyContactsActivity.class, onboarding(EmergencyContactsActivity.class)); }
    @Test public void contacts_normal() { open(EmergencyContactsActivity.class, null); }
    @Test public void profile_onboarding() { open(ProfileActivity.class, onboarding(ProfileActivity.class)); }
    @Test public void profile_tab() { open(ProfileActivity.class, null); }
    @Test public void permissions_onboarding() { open(PermissionsActivity.class, onboarding(PermissionsActivity.class)); }
    @Test public void permissions_normal() { open(PermissionsActivity.class, null); }
    @Test public void friends() { open(FriendsActivity.class, null); }
    @Test public void home() { open(HomeActivity.class, null); }
    @Test public void plan_ride() { open(PlanRideActivity.class, null); }
    @Test public void route_preview() {
        open(RoutePreviewActivity.class, new Intent(ApplicationProvider.getApplicationContext(), RoutePreviewActivity.class)
                .putExtra(Extras.MODE, "mountain").putExtra(Extras.DESTINATION, "Ourika Valley"));
    }
    @Test public void ride_details_leader() { open(RideDetailsActivity.class, ride(RideDetailsActivity.class, 1)); }
    @Test public void ride_details_invitation() { open(RideDetailsActivity.class, ride(RideDetailsActivity.class, 2)); }
    @Test public void chats() { open(ChatsActivity.class, null); }
    @Test public void chat() { open(ChatActivity.class, ride(ChatActivity.class, 1)); }
    @Test public void alarm() { open(AlarmActivity.class, ride(AlarmActivity.class, 1)); }
    @Test public void pre_ride_check() { open(PreRideCheckActivity.class, ride(PreRideCheckActivity.class, 1)); }
    @Test public void live_ride() { open(LiveRideActivity.class, ride(LiveRideActivity.class, 1)); }
    @Test public void crash_countdown() { open(CrashActivity.class, null); }
    @Test public void crash_send_now() {
        open(CrashActivity.class, new Intent(ApplicationProvider.getApplicationContext(), CrashActivity.class).putExtra(Extras.SEND_NOW, true));
    }
    @Test public void history() { open(HistoryActivity.class, null); }
    @Test public void settings() { open(SettingsActivity.class, null); }
    @Test public void map() { open(MapActivity.class, null); }
}
