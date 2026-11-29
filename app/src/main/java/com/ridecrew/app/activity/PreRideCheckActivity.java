/*
 * Projet       : Viree
 * Fichier      : PreRideCheckActivity.java
 * Description  : Verification avant depart : meteo fictive, niveau de batterie reel, autonomie, equipement coche et statut du detecteur de crash.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.ridecrew.app.R;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.model.Member;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.util.Ui;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Fmt;
import com.ridecrew.app.util.Prefs;

import java.util.Calendar;

/**
 * Derniere etape avant la sortie. La meteo est fictive (la vraie API Open-Meteo viendra plus tard) mais les
 * avertissements suivent les vraies regles : pluie au-dessus de 50 %, vent au-dessus de 40 km/h, batterie sous 40 %.
 * Le niveau de batterie, lui, est lu sur le telephone avec BatteryManager.
 */
public class PreRideCheckActivity extends BaseActivity {
    private Ride ride;
    private CheckBox helmet;
    private CheckBox jacket;
    private CheckBox bike;

    @Override
    protected int layoutRes() {
        return R.layout.activity_pre_ride_check;
    }

    @Override
    protected int bottomTab() {
        return BottomNav.RIDES;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        FakeData.init();
        setTitle(R.string.pre_title);
        ride = FakeData.rideById(getIntent().getIntExtra(Extras.RIDE_ID, 1));
        helmet = findViewById(R.id.checkHelmet);
        jacket = findViewById(R.id.checkJacket);
        bike = findViewById(R.id.checkBike);

        bindWeather();
        bindBattery();
        double km = ride.distanceKm;
        TextView fuel = findViewById(R.id.fuelText);
        fuel.setText(km > FakeData.fuelRangeKm * 0.8
                ? getString(R.string.pre_fuel_warn, Fmt.km(km), FakeData.fuelRangeKm)
                : getString(R.string.pre_fuel_ok, Fmt.km(km), FakeData.fuelRangeKm));

        final TextView crashStatus = findViewById(R.id.crashStatus);
        ToggleButton crash = findViewById(R.id.toggleCrash);
        crash.setChecked(Prefs.get(this, Prefs.CRASH_DETECTION, true));
        crashStatus.setText(crash.isChecked() ? R.string.pre_crash_on : R.string.pre_crash_off);
        crash.setOnCheckedChangeListener((b, checked) -> {
            Prefs.set(this, Prefs.CRASH_DETECTION, checked);
            com.ridecrew.app.util.Motion.pop(b);
            crashStatus.setText(checked ? R.string.pre_crash_on : R.string.pre_crash_off);
        });

        Button start = findViewById(R.id.btnStartJoin);
        start.setText(ride.iAmLeader() ? R.string.pre_start : R.string.pre_join);
        com.ridecrew.app.util.Ui.iconText(start, R.drawable.ic_rc_speed, 24);
        start.setOnClickListener(v -> {
            if (helmet.isChecked() && jacket.isChecked() && bike.isChecked()) {
                go();
            } else {
                // AlertDialog de confirmation si l'equipement n'est pas entierement verifie.
                Ui.show(new AlertDialog.Builder(this)
                        .setTitle(R.string.pre_unchecked_title)
                        .setMessage(R.string.pre_unchecked_message)
                        .setPositiveButton(R.string.pre_go_anyway, (d, w) -> go())
                        .setNegativeButton(R.string.pre_go_back, null)
                        );
            }
        });
    }

    /** Meteo fictive pour l'heure de depart ; valeurs deterministes pour pouvoir montrer chaque avertissement. */
    private void bindWeather() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ride.startMillis);
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int temp = 12 + (hour >= 10 ? 8 : 2) + ride.id % 3;
        int rain = (ride.id * 30 + hour) % 80;
        int wind = 18 + (ride.id * 13) % 30;
        ((TextView) findViewById(R.id.weatherSub)).setText(getString(R.string.pre_weather_sub, Fmt.time(ride.startMillis), ride.startName));
        ((TextView) findViewById(R.id.weatherTemp)).setText(getString(R.string.pre_temp_value, temp));
        ((TextView) findViewById(R.id.weatherRain)).setText(getString(R.string.pre_percent_value, rain));
        ((TextView) findViewById(R.id.weatherWind)).setText(getString(R.string.pre_wind_value, wind));
        TextView warning = findViewById(R.id.weatherWarning);
        if (rain > 50 || wind > 40) {
            warning.setVisibility(android.view.View.VISIBLE);
            warning.setText(rain > 50 ? R.string.pre_warn_rain : R.string.pre_warn_wind);
            com.ridecrew.app.util.Ui.iconText(warning, R.drawable.ic_rc_warning, 20);
        } else {
            warning.setVisibility(android.view.View.GONE);
        }
    }

    private void bindBattery() {
        Intent status = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int percent = 100;
        if (status != null) {
            int level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = status.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            if (level >= 0 && scale > 0) percent = Math.round(level * 100f / scale);
        }
        ((TextView) findViewById(R.id.batteryText)).setText(percent < 40
                ? getString(R.string.pre_battery_low, percent) : getString(R.string.pre_battery_ok, percent));
    }

    private void go() {
        Member me = ride.me();
        if (me != null && !Member.DECLINED.equals(me.status)) me.status = Member.CONFIRMED;
        Intent intent = new Intent(this, LiveRideActivity.class);
        intent.putExtra(Extras.RIDE_ID, ride.id);
        startActivity(intent);
        finish();
    }
}
