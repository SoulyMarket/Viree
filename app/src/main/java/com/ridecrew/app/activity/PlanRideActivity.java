/*
 * Projet       : RideCrew
 * Fichier      : PlanRideActivity.java
 * Description  : Ecran de planification d'une sortie : DatePickerDialog, TimePickerDialog, Spinner, autocompletion, mode de route, invitations.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;

import com.ridecrew.app.R;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.model.ChatMessage;
import com.ridecrew.app.model.Friend;
import com.ridecrew.app.model.Member;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Fmt;
import com.ridecrew.app.util.Motion;
import com.ridecrew.app.util.Prefs;
import com.ridecrew.app.util.Ui;
import com.ridecrew.app.view.NonScrollListView;
import com.ridecrew.app.view.RideMapView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

/**
 * Cree une sortie (party) : champs de saisie, choix de la date et de l'heure, mode de route en grille de cinq tuiles,
 * apercu des routes (activite RoutePreviewActivity, resultat renvoye par setResult) et selection des amis a inviter.
 * « Créer le groupe et envoyer les invitations » ajoute la sortie aux donnees fictives et ouvre le chat du groupe.
 */
public class PlanRideActivity extends BaseActivity {
    private static final String STATE_MODE = "mode";
    private static final String STATE_WHEN = "when";
    private static final String STATE_ROUTE_NAME = "route_name";
    private static final String STATE_ROUTE_KM = "route_km";

    private static final String[] MODES = {
            FakeData.MODE_FASTEST, FakeData.MODE_MOUNTAIN, FakeData.MODE_EMPTY, FakeData.MODE_CURVY, FakeData.MODE_OFFROAD};
    private static final int[] MODE_HINTS = {
            R.string.mode_fastest_hint, R.string.mode_mountain_hint, R.string.mode_empty_hint,
            R.string.mode_curvy_hint, R.string.mode_offroad_hint};

    private final Calendar when = Calendar.getInstance();
    private final List<Friend> pickable = new ArrayList<>();
    private final List<View> tiles = new ArrayList<>();
    private String mode = FakeData.MODE_MOUNTAIN;
    private String routeName = "";
    private double routeKm;

    private EditText inputTitle;
    private AutoCompleteTextView inputDestination;
    private EditText inputMeeting;
    private EditText inputStops;
    private Spinner spinnerStart;
    private Button btnDate;
    private Button btnTime;
    private TextView routeChosen;
    private NonScrollListView friendList;
    private RideMapView pinMap;
    private ActivityResultLauncher<Intent> routeLauncher;

    @Override
    protected int layoutRes() {
        return R.layout.activity_plan_ride;
    }

    @Override
    protected int bottomTab() {
        return BottomNav.RIDES;
    }

    @Override
    protected void onReady(@Nullable Bundle state) {
        FakeData.init();
        setTitle(R.string.plan_title);

        // Date par defaut : demain a 08:00, ou la valeur sauvegardee avant une rotation d'ecran.
        when.add(Calendar.DAY_OF_YEAR, 1);
        when.set(Calendar.HOUR_OF_DAY, 8);
        when.set(Calendar.MINUTE, 0);
        when.set(Calendar.SECOND, 0);
        if (state != null) {
            mode = state.getString(STATE_MODE, mode);
            when.setTimeInMillis(state.getLong(STATE_WHEN, when.getTimeInMillis()));
            routeName = state.getString(STATE_ROUTE_NAME, "");
            routeKm = state.getDouble(STATE_ROUTE_KM, 0);
        }

        inputTitle = findViewById(R.id.inputRideTitle);
        inputDestination = findViewById(R.id.inputDestination);
        inputMeeting = findViewById(R.id.inputMeeting);
        inputStops = findViewById(R.id.inputStops);
        spinnerStart = findViewById(R.id.spinnerStart);
        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        routeChosen = findViewById(R.id.routeChosen);
        friendList = findViewById(R.id.friendPickList);
        pinMap = findViewById(R.id.pinMap);

        // Autocompletion de la destination (ArrayAdapter de suggestions).
        inputDestination.setAdapter(new ArrayAdapter<>(this, R.layout.item_spinner, FakeData.PLACES));
        // Point de depart : Spinner.
        ArrayAdapter<String> startAdapter = new ArrayAdapter<>(this, R.layout.item_spinner, FakeData.START_POINTS);
        startAdapter.setDropDownViewResource(R.layout.item_spinner);
        spinnerStart.setAdapter(startAdapter);

        buildModeTiles();
        updateWhenButtons();
        updateRouteText();
        buildFriendList();

        btnDate.setOnClickListener(v -> new DatePickerDialog(this, R.style.Theme_RideCrew_Picker, (view, y, m, d) -> {
            when.set(y, m, d);
            updateWhenButtons();
        }, when.get(Calendar.YEAR), when.get(Calendar.MONTH), when.get(Calendar.DAY_OF_MONTH)).show());
        btnTime.setOnClickListener(v -> new TimePickerDialog(this, R.style.Theme_RideCrew_Picker, (view, h, min) -> {
            when.set(Calendar.HOUR_OF_DAY, h);
            when.set(Calendar.MINUTE, min);
            updateWhenButtons();
        }, when.get(Calendar.HOUR_OF_DAY), when.get(Calendar.MINUTE), true).show());

        findViewById(R.id.btnPin).setOnClickListener(v -> {
            boolean show = pinMap.getVisibility() != View.VISIBLE;
            pinMap.setVisibility(show ? View.VISIBLE : View.GONE);
        });
        pinMap.setRoutes(Collections.singletonList(new RideMapView.Route(FakeData.route(0.1f, 0.5f, 2f), true)));
        pinMap.setOnMapTapListener((x, y) -> {
            pinMap.setPin(x, y);
            Ui.toast(this, R.string.plan_pin_set);
        });

        routeLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                routeName = result.getData().getStringExtra(Extras.ROUTE_NAME);
                routeKm = result.getData().getDoubleExtra(Extras.DISTANCE_KM, 0);
                updateRouteText();
            }
        });
        findViewById(R.id.btnPreview).setOnClickListener(v -> {
            String dest = inputDestination.getText().toString().trim();
            if (dest.isEmpty()) {
                inputDestination.setError(getString(R.string.plan_error_destination));
                return;
            }
            Intent intent = new Intent(this, RoutePreviewActivity.class);
            intent.putExtra(Extras.MODE, mode);
            intent.putExtra(Extras.DESTINATION, dest);
            routeLauncher.launch(intent);
        });
        findViewById(R.id.btnCreate).setOnClickListener(v -> createRide());
        Ui.iconText((TextView) findViewById(R.id.btnCreate), R.drawable.ic_rc_add_ride, 24);
        Ui.iconText((TextView) findViewById(R.id.btnPreview), R.drawable.ic_rc_route, 22);
    }

    private void buildModeTiles() {
        GridLayout grid = findViewById(R.id.modeGrid);
        grid.removeAllViews();
        tiles.clear();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < MODES.length; i++) {
            View tile = inflater.inflate(R.layout.item_mode_tile, grid, false);
            ((TextView) tile.findViewById(R.id.tileLabel)).setText(Fmt.modeLabel(this, MODES[i]));
            ((TextView) tile.findViewById(R.id.tileHint)).setText(MODE_HINTS[i]);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED, 1f), GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            lp.height = Ui.dp(this, 76);
            lp.setMargins(Ui.dp(this, 5), Ui.dp(this, 5), Ui.dp(this, 5), Ui.dp(this, 5));
            tile.setLayoutParams(lp);
            final String m = MODES[i];
            tile.setOnClickListener(v -> {
                mode = m;
                Motion.pop(v);
                routeName = "";
                routeKm = 0;
                updateTiles();
                updateRouteText();
            });
            grid.addView(tile);
            tiles.add(tile);
        }
        updateTiles();
    }

    private void updateTiles() {
        for (int i = 0; i < tiles.size(); i++) {
            boolean selected = MODES[i].equals(mode);
            tiles.get(i).setBackgroundResource(selected ? R.drawable.bg_card_selected : R.drawable.bg_tile);
            tiles.get(i).setSelected(selected);
        }
    }

    private void buildFriendList() {
        pickable.clear();
        List<String> names = new ArrayList<>();
        for (Friend f : FakeData.friends) {
            if (f.relation == Friend.FRIEND) {
                pickable.add(f);
                names.add(f.name + "  @" + f.username);
            }
        }
        friendList.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        friendList.setAdapter(new ArrayAdapter<>(this, R.layout.item_friend_pick, names));
        findViewById(R.id.inviteEmpty).setVisibility(names.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void updateWhenButtons() {
        btnDate.setText(Fmt.day(when.getTimeInMillis()));
        btnTime.setText(Fmt.time(when.getTimeInMillis()));
    }

    private void updateRouteText() {
        if (routeName.isEmpty()) {
            routeChosen.setVisibility(View.GONE);
        } else {
            routeChosen.setVisibility(View.VISIBLE);
            routeChosen.setText(getString(R.string.plan_route_chosen, routeName, Fmt.km(routeKm)));
        }
    }

    private void createRide() {
        String title = inputTitle.getText().toString().trim();
        String destination = inputDestination.getText().toString().trim();
        if (title.isEmpty()) { inputTitle.setError(getString(R.string.plan_error_title)); return; }
        if (destination.isEmpty()) { inputDestination.setError(getString(R.string.plan_error_destination)); return; }
        if (when.getTimeInMillis() <= System.currentTimeMillis()) { Ui.toast(this, R.string.plan_error_past); return; }

        int id = 1;
        for (Ride r : FakeData.rides) id = Math.max(id, r.id + 1);
        Ride ride = new Ride(id, title, when.getTimeInMillis(), mode, spinnerStart.getSelectedItem().toString(), destination);
        ride.meetingPoint = inputMeeting.getText().toString().trim().isEmpty() ? ride.startName : inputMeeting.getText().toString().trim();
        for (String line : inputStops.getText().toString().split("\n")) {
            if (!line.trim().isEmpty()) ride.stops.add(line.trim());
        }
        ride.distanceKm = routeKm > 0 ? routeKm : 60;
        ride.durationMin = (int) (ride.distanceKm * 1.4);
        ride.members.add(new Member("Moi", Member.ROLE_LEADER, Member.ACCEPTED, true));
        SparseBooleanArray checked = friendList.getCheckedItemPositions();
        for (int i = 0; i < pickable.size(); i++) {
            if (checked.get(i)) ride.members.add(new Member(pickable.get(i).name, Member.ROLE_MEMBER, Member.INVITED, false));
        }
        FakeData.rides.add(ride);
        FakeData.messagesFor(id).add(new ChatMessage(ChatMessage.SYSTEM, "", getString(R.string.plan_party_created, Prefs.userName(this)),
                System.currentTimeMillis(), false));

        Intent chat = new Intent(this, ChatActivity.class);
        chat.putExtra(Extras.RIDE_ID, id);
        startActivity(chat);
        finish();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_MODE, mode);
        outState.putLong(STATE_WHEN, when.getTimeInMillis());
        outState.putString(STATE_ROUTE_NAME, routeName);
        outState.putDouble(STATE_ROUTE_KM, routeKm);
    }
}
