/*
 * Projet       : Viree
 * Fichier      : ScreenshotsTest.java
 * Description  : Dessine chaque ecran de l'application dans un fichier PNG (app/build/screenshots) pour le visualiser sans telephone.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app;

import static org.junit.Assert.assertTrue;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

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

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Chaque test ouvre un ecran avec un telephone de 412 x 892 dp (xxhdpi), fige les animations dans leur etat final, puis
 * enregistre l'image dans app/build/screenshots/NN_nom.png. Lancer : gradlew testDebugUnitTest --tests "*ScreenshotsTest".
 * Ce n'est pas un rendu pixel-parfait d'un vrai telephone (pas de flou d'arriere-plan ni de barres systeme), mais il montre
 * la mise en page, les couleurs, les polices et les icones.
 */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34, qualifiers = "w412dp-h892dp-xxhdpi")
public class ScreenshotsTest {

    @Before
    public void freezeAnimations() throws Exception {
        ValueAnimator.class.getMethod("setDurationScale", float.class).invoke(null, 0f);
    }

    private static Intent intent(Class<?> type, Object... extras) {
        Intent i = new Intent(ApplicationProvider.getApplicationContext(), type);
        for (int k = 0; k + 1 < extras.length; k += 2) {
            String key = (String) extras[k];
            Object v = extras[k + 1];
            if (v instanceof Integer) i.putExtra(key, (Integer) v);
            else if (v instanceof Boolean) i.putExtra(key, (Boolean) v);
            else i.putExtra(key, String.valueOf(v));
        }
        return i;
    }

    private static <T extends Activity> T open(Class<T> type, Intent intent) {
        return Robolectric.buildActivity(type, intent).setup().visible().get();
    }

    /** Les animations de liste (layoutAnimation) cachent les lignes tant qu'elles n'ont pas joue : on les coupe pour dessiner l'etat final. */
    private static void stopLayoutAnimations(View v) {
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            g.setLayoutAnimation(null);
            for (int i = 0; i < g.getChildCount(); i++) {
                g.getChildAt(i).clearAnimation();
                stopLayoutAnimations(g.getChildAt(i));
            }
        }
    }

    private static void shoot(Activity a, String name) throws IOException {
        View decor = a.getWindow().getDecorView();
        int w = a.getResources().getDisplayMetrics().widthPixels;
        int h = a.getResources().getDisplayMetrics().heightPixels;
        decor.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, w, h);
        stopLayoutAnimations(decor);
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        decor.draw(new Canvas(bitmap));
        File dir = new File("build/screenshots");
        assertTrue(dir.exists() || dir.mkdirs());
        try (FileOutputStream out = new FileOutputStream(new File(dir, name + ".png"))) {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out));
        }
    }

    @Test public void s01_login() throws IOException { shoot(open(AuthActivity.class, intent(AuthActivity.class)), "01_connexion"); }

    @Test public void s02_signup() throws IOException {
        AuthActivity a = open(AuthActivity.class, intent(AuthActivity.class));
        a.findViewById(R.id.authSwitch).performClick();
        shoot(a, "02_inscription");
    }

    @Test public void s03_home() throws IOException { shoot(open(HomeActivity.class, intent(HomeActivity.class)), "03_accueil"); }
    @Test public void s04_chats() throws IOException { shoot(open(ChatsActivity.class, intent(ChatsActivity.class)), "04_discussions"); }
    @Test public void s05_map() throws IOException { shoot(open(MapActivity.class, intent(MapActivity.class)), "05_carte"); }
    @Test public void s06_profile() throws IOException { shoot(open(ProfileActivity.class, intent(ProfileActivity.class)), "06_profil"); }
    @Test public void s07_plan() throws IOException { shoot(open(PlanRideActivity.class, intent(PlanRideActivity.class)), "07_planifier"); }
    @Test public void s08_details() throws IOException { shoot(open(RideDetailsActivity.class, intent(RideDetailsActivity.class, Extras.RIDE_ID, 1)), "08_detail_sortie"); }
    @Test public void s09_chat() throws IOException { shoot(open(ChatActivity.class, intent(ChatActivity.class, Extras.RIDE_ID, 1)), "09_chat"); }
    @Test public void s10_precheck() throws IOException { shoot(open(PreRideCheckActivity.class, intent(PreRideCheckActivity.class, Extras.RIDE_ID, 1)), "10_verification"); }
    @Test public void s11_live() throws IOException { shoot(open(LiveRideActivity.class, intent(LiveRideActivity.class, Extras.RIDE_ID, 1)), "11_sortie_en_cours"); }
    @Test public void s12_alarm() throws IOException { shoot(open(AlarmActivity.class, intent(AlarmActivity.class, Extras.RIDE_ID, 1)), "12_alarme"); }
    @Test public void s13_crash() throws IOException { shoot(open(CrashActivity.class, intent(CrashActivity.class, Extras.RIDE_ID, 1)), "13_crash"); }
    @Test public void s14_history() throws IOException { shoot(open(HistoryActivity.class, intent(HistoryActivity.class)), "14_historique"); }
    @Test public void s15_settings() throws IOException { shoot(open(SettingsActivity.class, intent(SettingsActivity.class)), "15_reglages"); }
    @Test public void s16_friends() throws IOException { shoot(open(FriendsActivity.class, intent(FriendsActivity.class)), "16_amis"); }
    @Test public void s17_contacts() throws IOException { shoot(open(EmergencyContactsActivity.class, intent(EmergencyContactsActivity.class)), "17_contacts_urgence"); }
    @Test public void s18_permissions() throws IOException { shoot(open(PermissionsActivity.class, intent(PermissionsActivity.class)), "18_permissions"); }
    @Test public void s19_route() throws IOException { shoot(open(RoutePreviewActivity.class, intent(RoutePreviewActivity.class, Extras.MODE, "mountain", Extras.DESTINATION, "Ourika")), "19_apercu_route"); }
}
