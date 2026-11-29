/*
 * Projet       : Viree
 * Fichier      : SettingsActivity.java
 * Description  : Reglages « Confidentialité et cartes » : interrupteurs, Spinner du compte a rebours, cache cartes, signalement et outils de debug.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ToggleButton;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;

import com.ridecrew.app.BuildConfig;
import com.ridecrew.app.R;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.receiver.AlarmReceiver;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Prefs;
import com.ridecrew.app.util.Ui;

import java.util.Locale;

/**
 * Reglages de confidentialite et de securite. « Partager ma position en direct » n'a de sens que pendant une sortie : hors sortie
 * l'interrupteur est desactive. La section debug n'existe que dans les builds de debogage (BuildConfig.DEBUG).
 */
public class SettingsActivity extends BaseActivity {
    private static final int[] COUNTDOWN_CHOICES = {10, 15, 20, 30, 45, 60};
    private static final String KEY_CACHE_MB = "offline_cache_mb";

    private TextView cacheSize;

    @Override
    protected int layoutRes() {
        return R.layout.activity_settings;
    }

    @Override
    protected int bottomTab() {
        return BottomNav.PROFILE;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        FakeData.init();
        setTitle(R.string.settings_title);

        Ui.iconText((TextView) findViewById(R.id.titlePrivacy), R.drawable.ic_rc_shield, 22);
        Ui.iconText((TextView) findViewById(R.id.titleOffline), R.drawable.ic_rc_map, 22);
        Ui.iconText((TextView) findViewById(R.id.titleSafety), R.drawable.ic_rc_crash, 24);
        Ui.iconText((TextView) findViewById(R.id.titleDebug), R.drawable.ic_rc_settings, 22);
        ViewGroup privacy = findViewById(R.id.privacyContainer);
        boolean rideActive = FakeData.activeRideId != -1;
        ToggleButton share = addToggle(privacy, R.string.settings_share, rideActive ? R.string.settings_share_hint_active : R.string.settings_share_hint, Prefs.SHARE_LOCATION, true);
        share.setEnabled(rideActive);
        if (!rideActive) share.setChecked(false);
        addToggle(privacy, R.string.settings_medical, R.string.settings_medical_hint, Prefs.MEDICAL_IN_ALERTS, false);

        ViewGroup safety = findViewById(R.id.safetyContainer);
        addToggle(safety, R.string.pre_crash, R.string.settings_crash_hint, Prefs.CRASH_DETECTION, true);
        addToggle(safety, R.string.settings_silent, R.string.settings_silent_hint, Prefs.SILENT_WARNING, true);

        setupCountdown();

        findViewById(R.id.btnBlocked).setOnClickListener(v -> startActivity(new Intent(this, FriendsActivity.class)));
        findViewById(R.id.btnReportProblem).setOnClickListener(v -> showReportProblem());

        cacheSize = findViewById(R.id.cacheSize);
        updateCache();
        findViewById(R.id.btnClearCache).setOnClickListener(v -> Ui.show(new AlertDialog.Builder(this)
                .setTitle(R.string.settings_clear_title)
                .setMessage(R.string.settings_clear_message)
                .setPositiveButton(R.string.settings_clear_cache, (d, w) -> {
                    Prefs.setString(this, KEY_CACHE_MB, "0");
                    updateCache();
                })
                .setNegativeButton(R.string.action_cancel, null)
                ));

        if (BuildConfig.DEBUG) {
            findViewById(R.id.debugSection).setVisibility(View.VISIBLE);
            findViewById(R.id.btnSimulateCrash).setOnClickListener(v -> {
                Intent intent = new Intent(this, CrashActivity.class);
                intent.putExtra(Extras.CRASH_REASON, getString(R.string.crash_reason_default));
                startActivity(intent);
            });
            findViewById(R.id.btnTestAlarm).setOnClickListener(v -> scheduleTestAlarm());
            findViewById(R.id.btnFakeRide).setOnClickListener(v -> {
                Intent intent = new Intent(this, LiveRideActivity.class);
                intent.putExtra(Extras.RIDE_ID, 1);
                startActivity(intent);
            });
        }
    }

    private ToggleButton addToggle(ViewGroup parent, @StringRes int title, @StringRes int hint, final String key, boolean def) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_setting_toggle, parent, false);
        ((TextView) row.findViewById(R.id.settingTitle)).setText(title);
        ((TextView) row.findViewById(R.id.settingHint)).setText(hint);
        ToggleButton toggle = row.findViewById(R.id.settingToggle);
        toggle.setContentDescription(getString(title));
        toggle.setChecked(Prefs.get(this, key, def));
        toggle.setOnCheckedChangeListener((b, checked) -> { Prefs.set(this, key, checked); com.ridecrew.app.util.Motion.pop(b); });
        parent.addView(row);
        return toggle;
    }

    private void setupCountdown() {
        Spinner spinner = findViewById(R.id.spinnerCountdown);
        String[] labels = new String[COUNTDOWN_CHOICES.length];
        int current = Prefs.countdownSeconds(this);
        int selected = 0;
        for (int i = 0; i < COUNTDOWN_CHOICES.length; i++) {
            labels[i] = getString(R.string.settings_seconds, COUNTDOWN_CHOICES[i]);
            if (COUNTDOWN_CHOICES[i] == current) selected = i;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.item_spinner, labels);
        adapter.setDropDownViewResource(R.layout.item_spinner);
        spinner.setAdapter(adapter);
        spinner.setSelection(selected);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Prefs.setCountdownSeconds(SettingsActivity.this, COUNTDOWN_CHOICES[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void updateCache() {
        double mb = Double.parseDouble(Prefs.getString(this, KEY_CACHE_MB, "38.4"));
        cacheSize.setText(getString(R.string.settings_cache_size, String.format(Locale.FRANCE, "%.1f", mb)));
    }

    private void showReportProblem() {
        final EditText text = new EditText(this);
        text.setHint(R.string.settings_report_hint);
        text.setMinLines(3);
        text.setGravity(android.view.Gravity.TOP);
        FrameLayout box = new FrameLayout(this);
        int pad = Ui.dp(this, 20);
        box.setPadding(pad, Ui.dp(this, 8), pad, 0);
        box.addView(text);
        Ui.show(new AlertDialog.Builder(this)
                .setTitle(R.string.settings_report_problem)
                .setView(box)
                .setPositiveButton(R.string.friends_report_send, (d, w) ->
                        Ui.toast(this, text.getText().toString().trim().isEmpty() ? R.string.friends_report_needed : R.string.settings_report_thanks))
                .setNegativeButton(R.string.action_cancel, null)
                );
    }

    /** Debug : programme l'alarme de la sortie n°1 dans une minute avec AlarmManager.setAlarmClock. */
    private void scheduleTestAlarm() {
        AlarmManager alarms = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent fire = new Intent(this, AlarmReceiver.class);
        fire.putExtra(Extras.RIDE_ID, 1);
        PendingIntent operation = PendingIntent.getBroadcast(this, 1, fire, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent show = PendingIntent.getActivity(this, 2, new Intent(this, HomeActivity.class), PendingIntent.FLAG_IMMUTABLE);
        long at = System.currentTimeMillis() + 60_000L;
        alarms.setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), operation);
        Ui.toast(this, R.string.settings_alarm_scheduled);
    }
}
