/*
 * Projet       : RideCrew
 * Fichier      : PermissionsActivity.java
 * Description  : Ecran des permissions : explique et demande chacune (localisation, notifications, SMS, alarmes exactes, plein ecran, batterie).
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.ridecrew.app.R;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;

import java.util.ArrayList;
import java.util.List;

/**
 * Chaque ligne explique pourquoi la permission sert, affiche son etat et propose « Corriger » quand elle est refusee.
 * Les permissions d'execution ouvrent la boite de dialogue du systeme ; les autres ouvrent la bonne page de reglages.
 * « Tout autoriser » les parcourt une par une. L'etat est relu a chaque retour sur l'ecran (onResume).
 */
public class PermissionsActivity extends BaseActivity {

    private static class Item {
        final int icon;
        final int title;
        final int why;
        final Check check;
        final Runnable request;

        Item(int icon, int title, int why, Check check, Runnable request) {
            this.icon = icon;
            this.title = title;
            this.why = why;
            this.check = check;
            this.request = request;
        }
    }

    private interface Check {
        boolean granted();
    }

    private final List<Item> items = new ArrayList<>();
    private ArrayAdapter<Item> adapter;
    private ActivityResultLauncher<String[]> runtimeLauncher;
    private ActivityResultLauncher<Intent> settingsLauncher;
    private boolean onboarding;
    private boolean running;
    private int nextIndex;

    @Override
    protected int layoutRes() {
        return R.layout.activity_permissions;
    }

    private boolean onboardingFlag() {
        return getIntent() != null && getIntent().getBooleanExtra(Extras.ONBOARDING, false);
    }

    @Override
    protected boolean showUpButton() {
        return !onboardingFlag();
    }

    @Override
    protected int bottomTab() {
        return onboardingFlag() ? BottomNav.NONE : BottomNav.PROFILE;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        onboarding = onboardingFlag();
        setTitle(R.string.permissions_title);

        runtimeLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), r -> continueWalk());
        settingsLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), r -> continueWalk());

        final Context c = this;
        items.add(new Item(R.drawable.ic_rc_map, R.string.perm_location, R.string.perm_location_why,
                () -> granted(Manifest.permission.ACCESS_FINE_LOCATION),
                () -> runtimeLauncher.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})));
        items.add(new Item(R.drawable.ic_rc_bell, R.string.perm_notifications, R.string.perm_notifications_why,
                () -> Build.VERSION.SDK_INT < 33 || granted(Manifest.permission.POST_NOTIFICATIONS),
                () -> runtimeLauncher.launch(new String[]{Manifest.permission.POST_NOTIFICATIONS})));
        items.add(new Item(R.drawable.ic_rc_chat, R.string.perm_sms, R.string.perm_sms_why,
                () -> granted(Manifest.permission.SEND_SMS),
                () -> runtimeLauncher.launch(new String[]{Manifest.permission.SEND_SMS})));
        items.add(new Item(R.drawable.ic_rc_alarm, R.string.perm_alarms, R.string.perm_alarms_why,
                () -> Build.VERSION.SDK_INT < 31 || ((AlarmManager) getSystemService(ALARM_SERVICE)).canScheduleExactAlarms(),
                () -> openSettings(Build.VERSION.SDK_INT >= 31 ? Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM : Settings.ACTION_APPLICATION_DETAILS_SETTINGS)));
        items.add(new Item(R.drawable.ic_rc_warning, R.string.perm_fullscreen, R.string.perm_fullscreen_why,
                () -> Build.VERSION.SDK_INT < 34 || getSystemService(NotificationManager.class).canUseFullScreenIntent(),
                () -> openSettings(Build.VERSION.SDK_INT >= 34 ? Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT : Settings.ACTION_APPLICATION_DETAILS_SETTINGS)));
        items.add(new Item(R.drawable.ic_rc_settings, R.string.perm_battery, R.string.perm_battery_why,
                () -> ((PowerManager) getSystemService(POWER_SERVICE)).isIgnoringBatteryOptimizations(getPackageName()),
                () -> openSettings(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)));

        adapter = new ArrayAdapter<Item>(this, 0, items) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View row = convertView != null ? convertView : LayoutInflater.from(c).inflate(R.layout.item_permission, parent, false);
                final Item item = items.get(position);
                boolean ok = item.check.granted();
                android.widget.ImageView permIcon = row.findViewById(R.id.permIcon);
                permIcon.setImageResource(item.icon);
                permIcon.setColorFilter(ContextCompat.getColor(c, ok ? R.color.accent : R.color.text_secondary));
                ((TextView) row.findViewById(R.id.permTitle)).setText(item.title);
                ((TextView) row.findViewById(R.id.permWhy)).setText(item.why);
                TextView status = row.findViewById(R.id.permStatus);
                status.setText(ok ? R.string.permissions_allowed : R.string.permissions_off);
                status.setTextColor(ContextCompat.getColor(c, ok ? R.color.accent : R.color.text_secondary));
                Button fix = row.findViewById(R.id.permFix);
                fix.setVisibility(ok ? View.GONE : View.VISIBLE);
                fix.setOnClickListener(v -> item.request.run());
                return row;
            }

            @Override
            public boolean isEnabled(int position) {
                return false;
            }
        };
        ((ListView) findViewById(R.id.permissionsList)).setAdapter(adapter);

        findViewById(R.id.btnAllowAll).setOnClickListener(v -> {
            running = true;
            nextIndex = 0;
            continueWalk();
        });
        Button done = findViewById(R.id.btnPermDone);
        done.setText(onboarding ? R.string.permissions_finish : R.string.permissions_done);
        done.setOnClickListener(v -> {
            if (onboarding) {
                Intent home = new Intent(this, HomeActivity.class);
                home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(home);
            }
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged();
    }

    /** Demande la prochaine permission manquante de la liste. */
    private void continueWalk() {
        adapter.notifyDataSetChanged();
        if (!running) return;
        while (nextIndex < items.size()) {
            Item item = items.get(nextIndex++);
            if (!item.check.granted()) {
                item.request.run();
                return;
            }
        }
        running = false;
    }

    private boolean granted(String permission) {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressWarnings("BatteryLife")
    private void openSettings(String action) {
        Intent intent = new Intent(action);
        intent.setData(Uri.parse("package:" + getPackageName()));
        try {
            settingsLauncher.launch(intent);
        } catch (Exception e) {
            running = false;
        }
    }
}
