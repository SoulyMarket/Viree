/*
 * Projet       : RideCrew
 * Fichier      : RoutePreviewActivity.java
 * Description  : Apercu des routes candidates : carte, cartes explicatives, alerte carburant et renvoi du choix par setResult().
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.ridecrew.app.R;
import com.ridecrew.app.adapter.RouteOptionAdapter;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.model.RouteOption;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Fmt;
import com.ridecrew.app.view.RideMapView;

import java.util.ArrayList;
import java.util.List;

/**
 * Recoit MODE et DESTINATION par Intent, affiche jusqu'a trois routes (la meilleure pour le mode en couleur de route,
 * les autres en gris) et renvoie la route choisie a l'ecran de planification avec setResult().
 * Les routes sont fictives ; le calcul reel (OpenRouteService, notation par regles « Route intelligente ») viendra plus tard.
 */
public class RoutePreviewActivity extends BaseActivity {
    private List<RouteOption> options;
    private RouteOptionAdapter adapter;
    private RideMapView map;
    private TextView fuelWarning;
    private int selected;

    @Override
    protected int layoutRes() {
        return R.layout.activity_route_preview;
    }

    @Override
    protected int bottomTab() {
        return BottomNav.RIDES;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        setTitle(R.string.routes_title);
        String mode = getIntent().getStringExtra(Extras.MODE);
        String destination = getIntent().getStringExtra(Extras.DESTINATION);
        if (mode == null) mode = FakeData.MODE_FASTEST;
        if (getSupportActionBar() != null) getSupportActionBar().setSubtitle(destination);

        // Distance de base fictive, differente pour chaque destination.
        double base = 45 + (destination == null ? 0 : Math.abs(destination.hashCode()) % 60);
        options = FakeData.routeOptions(mode, base);
        adapter = new RouteOptionAdapter(this, options);
        selected = savedInstanceState != null ? savedInstanceState.getInt("selected", 0) : 0;
        adapter.setSelected(selected);

        map = findViewById(R.id.routesMap);
        fuelWarning = findViewById(R.id.fuelWarning);
        ((TextView) findViewById(R.id.smartNote)).setText(getString(R.string.routes_smart_note, Fmt.modeLabel(this, mode)));

        ListView list = findViewById(R.id.routesList);
        list.setAdapter(adapter);
        list.setOnItemClickListener((p, v, position, id) -> {
            selected = position;
            adapter.setSelected(position);
            refreshMap();
        });
        com.ridecrew.app.util.Ui.iconText((TextView) findViewById(R.id.btnUseRoute), R.drawable.ic_rc_check, 22);
        findViewById(R.id.btnUseRoute).setOnClickListener(v -> {
            RouteOption r = options.get(selected);
            Intent result = new Intent();
            result.putExtra(Extras.ROUTE_NAME, r.name);
            result.putExtra(Extras.DISTANCE_KM, r.distanceKm);
            setResult(RESULT_OK, result);
            finish();
        });
        refreshMap();
    }

    private void refreshMap() {
        List<RideMapView.Route> routes = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            routes.add(new RideMapView.Route(options.get(i).points, i == selected));
        }
        map.setRoutes(routes);
        List<RideMapView.Rider> pins = new ArrayList<>();
        pins.add(new RideMapView.Rider(getString(R.string.routes_start), 0.22f, 0.95f, false));
        pins.add(new RideMapView.Rider(getString(R.string.routes_end), 0.78f, 0.05f, false));
        map.setRiders(pins);

        RouteOption r = options.get(selected);
        double limit = FakeData.fuelRangeKm * 0.8;
        if (r.distanceKm > limit) {
            fuelWarning.setVisibility(View.VISIBLE);
            fuelWarning.setText(getString(R.string.routes_fuel_warning, Fmt.km(r.distanceKm), FakeData.fuelRangeKm));
            com.ridecrew.app.util.Ui.iconText(fuelWarning, R.drawable.ic_rc_warning, 22);
        } else {
            fuelWarning.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("selected", selected);
    }
}
