/*
 * Projet       : RideCrew
 * Fichier      : MapActivity.java
 * Description  : Ecran de l'onglet Map : carte stylisee avec la route et les membres de la prochaine sortie.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.ridecrew.app.R;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Fmt;
import com.ridecrew.app.view.RideMapView;

import java.util.ArrayList;
import java.util.List;

/** Carte generale. Les positions sont fictives ; la vraie carte et le GPS arrivent dans une etape ulterieure. */
public class MapActivity extends BaseActivity {
    @Override
    protected int layoutRes() {
        return R.layout.activity_map;
    }

    @Override
    protected boolean showUpButton() {
        return false;
    }

    @Override
    protected int bottomTab() {
        return BottomNav.MAP;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        FakeData.init();
        setTitle(R.string.map_title);
        final Ride next = FakeData.nextRide();
        RideMapView map = findViewById(R.id.mapView);
        TextView title = findViewById(R.id.mapTitle);
        TextView subtitle = findViewById(R.id.mapSubtitle);
        View open = findViewById(R.id.btnMapOpen);
        com.ridecrew.app.util.Ui.iconText((TextView) open, R.drawable.ic_rc_route, 22);

        List<RideMapView.Route> routes = new ArrayList<>();
        List<RideMapView.Rider> riders = new ArrayList<>();
        if (next == null) {
            title.setText(R.string.map_no_ride);
            subtitle.setText(R.string.map_no_ride_hint);
            open.setVisibility(View.GONE);
        } else {
            routes.add(new RideMapView.Route(FakeData.route(0.12f, 0.5f, 2.0f), true));
            riders.add(new RideMapView.Rider(getString(R.string.chat_you), 0.3f, 0.82f, true));
            title.setText(next.title);
            subtitle.setText(getString(R.string.map_subtitle, Fmt.dayTime(next.startMillis), next.meetingPoint));
            open.setOnClickListener(v -> {
                Intent intent = new Intent(this, RideDetailsActivity.class);
                intent.putExtra(Extras.RIDE_ID, next.id);
                startActivity(intent);
            });
        }
        map.setRoutes(routes);
        map.setRiders(riders);
        map.setSelfProgress(0.08f);
    }
}
