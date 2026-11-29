/*
 * Projet       : Viree
 * Fichier      : ProfileActivity.java
 * Description  : Ecran du profil motard (onglet Profile) : saisie, liens vers les autres ecrans et deconnexion confirmee par AlertDialog.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.ridecrew.app.R;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Prefs;
import com.ridecrew.app.util.Ui;

/**
 * Profil du motard. Utilise comme onglet "Profile", et comme deuxieme etape du parcours d'inscription
 * (extra ONBOARDING) ou les liens sont masques et le bouton devient « Enregistrer et continuer ».
 */
public class ProfileActivity extends BaseActivity {
    private boolean onboarding;

    @Override
    protected int layoutRes() {
        return R.layout.activity_profile;
    }

    private boolean onboardingFlag() {
        return getIntent() != null && getIntent().getBooleanExtra(Extras.ONBOARDING, false);
    }

    @Override
    protected boolean showUpButton() {
        return false;
    }

    @Override
    protected int bottomTab() {
        return onboardingFlag() ? BottomNav.NONE : BottomNav.PROFILE;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        onboarding = onboardingFlag();
        setTitle(R.string.profile_title);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayShowTitleEnabled(false);   // grand titre dans la page

        final EditText name = findViewById(R.id.inputProfileName);
        final EditText city = findViewById(R.id.inputCity);
        final EditText bike = findViewById(R.id.inputBike);
        final EditText fuel = findViewById(R.id.inputFuel);
        TextView avatar = findViewById(R.id.avatar);

        String saved = Prefs.userName(this);
        name.setText(saved);
        city.setText(Prefs.getString(this, "profile_city", "Marrakech"));
        bike.setText(Prefs.getString(this, "profile_bike", ""));
        fuel.setText(String.valueOf(FakeData.fuelRangeKm));
        avatar.setText(saved.isEmpty() ? "?" : saved.substring(0, 1).toUpperCase());

        findViewById(R.id.accountSection).setVisibility(onboarding ? View.GONE : View.VISIBLE);
        ((android.widget.Button) findViewById(R.id.btnSaveProfile))
                .setText(onboarding ? R.string.profile_save_continue : R.string.profile_save);

        findViewById(R.id.btnContacts).setOnClickListener(v -> startActivity(new Intent(this, EmergencyContactsActivity.class)));
        findViewById(R.id.btnFriends).setOnClickListener(v -> startActivity(new Intent(this, FriendsActivity.class)));
        findViewById(R.id.btnHistory).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnSettings).setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.btnPermissions).setOnClickListener(v -> startActivity(new Intent(this, PermissionsActivity.class)));
        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
        Ui.iconText((TextView) findViewById(R.id.btnContacts), R.drawable.ic_rc_shield, 18);
        Ui.iconText((TextView) findViewById(R.id.btnFriends), R.drawable.ic_rc_group, 18);
        Ui.iconText((TextView) findViewById(R.id.btnHistory), R.drawable.ic_rc_speed, 20);
        Ui.iconText((TextView) findViewById(R.id.btnSettings), R.drawable.ic_rc_settings, 18);
        Ui.iconText((TextView) findViewById(R.id.btnPermissions), R.drawable.ic_rc_check, 18);
        Ui.iconText((TextView) findViewById(R.id.btnLogout), R.drawable.ic_rc_person, 18);

        findViewById(R.id.btnSaveProfile).setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            if (n.isEmpty()) {
                name.setError(getString(R.string.error_name));
                return;
            }
            Prefs.setUserName(this, n);
            Prefs.setString(this, "profile_city", city.getText().toString().trim());
            Prefs.setString(this, "profile_bike", bike.getText().toString().trim());
            String f = fuel.getText().toString().trim();
            if (!f.isEmpty()) FakeData.fuelRangeKm = Integer.parseInt(f);
            avatar.setText(n.substring(0, 1).toUpperCase());
            Ui.toast(this, R.string.profile_saved);
            if (onboarding) {
                Intent next = new Intent(this, PermissionsActivity.class);
                next.putExtra(Extras.ONBOARDING, true);
                startActivity(next);
                finish();
            }
        });
    }

    private void confirmLogout() {
        Ui.show(new AlertDialog.Builder(this)
                .setTitle(R.string.profile_logout_title)
                .setMessage(R.string.profile_logout_message)
                .setPositiveButton(R.string.profile_logout, (d, w) -> {
                    Intent intent = new Intent(this, AuthActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton(R.string.action_cancel, null)
                );
    }
}
