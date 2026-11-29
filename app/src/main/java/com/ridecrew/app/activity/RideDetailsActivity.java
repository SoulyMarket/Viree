/*
 * Projet       : Viree
 * Fichier      : RideDetailsActivity.java
 * Description  : Detail d'une sortie : rendez-vous, route, membres et roles, serre-file, reprogrammation, depart et sortie du groupe.
 * Responsable(s) :
 *   - Nom Prénom
 */
package com.ridecrew.app.activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.ridecrew.app.R;
import com.ridecrew.app.adapter.MemberAdapter;
import com.ridecrew.app.data.FakeData;
import com.ridecrew.app.model.ChatMessage;
import com.ridecrew.app.model.Member;
import com.ridecrew.app.model.Ride;
import com.ridecrew.app.util.BottomNav;
import com.ridecrew.app.util.Extras;
import com.ridecrew.app.util.Fmt;
import com.ridecrew.app.util.Ui;
import com.ridecrew.app.view.NonScrollListView;
import com.ridecrew.app.view.RideMapView;

import java.util.Calendar;
import java.util.Collections;

/**
 * Recoit RIDE_ID par Intent. Le leader (createur) peut nommer un serre-file, autoriser les retardataires,
 * reprogrammer (ce qui annule les confirmations) et demarrer la sortie a partir de 15 minutes avant l'heure.
 */
public class RideDetailsActivity extends BaseActivity {
    private static final long START_WINDOW_MS = 15 * 60 * 1000L;

    private Ride ride;
    private MemberAdapter adapter;
    private boolean leader;

    @Override
    protected int layoutRes() {
        return R.layout.activity_ride_details;
    }

    @Override
    protected int bottomTab() {
        return BottomNav.RIDES;
    }

    @Override
    protected void onReady(@Nullable Bundle savedInstanceState) {
        FakeData.init();
        ride = FakeData.rideById(getIntent().getIntExtra(Extras.RIDE_ID, 1));
        leader = ride.iAmLeader();
        setTitle(ride.title);

        adapter = new MemberAdapter(this, ride.members, leader, this::showMemberMenu);
        NonScrollListView members = findViewById(R.id.membersList);
        members.setAdapter(adapter);
        members.setOnItemClickListener((p, v, position, id) -> {
            Member m = ride.members.get(position);
            Ui.show(new AlertDialog.Builder(this)
                    .setTitle(m.me ? getString(R.string.chat_you) : m.name)
                    .setMessage(getString(R.string.details_member_info, Ui.roleLabel(this, m.role), Ui.statusLabel(this, m.status)))
                    .setPositiveButton(R.string.action_ok, null)
                    );
        });

        ToggleButton late = findViewById(R.id.toggleLate);
        late.setChecked(ride.lateJoinAllowed);
        late.setEnabled(leader);
        late.setOnCheckedChangeListener((b, checked) -> { ride.lateJoinAllowed = checked; com.ridecrew.app.util.Motion.pop(b); });
        findViewById(R.id.lateHint).setVisibility(leader ? View.VISIBLE : View.GONE);

        findViewById(R.id.btnDetailsChat).setOnClickListener(v -> openChat());
        Button reschedule = findViewById(R.id.btnReschedule);
        reschedule.setVisibility(leader ? View.VISIBLE : View.GONE);
        reschedule.setOnClickListener(v -> pickNewDate());
        Button leave = findViewById(R.id.btnLeave);
        leave.setText(leader ? R.string.details_cancel_ride : R.string.details_leave);
        leave.setOnClickListener(v -> confirmLeave());
        findViewById(R.id.btnPreCheck).setOnClickListener(v -> {
            Intent intent = new Intent(this, PreRideCheckActivity.class);
            intent.putExtra(Extras.RIDE_ID, ride.id);
            startActivity(intent);
        });
        findViewById(R.id.btnStart).setOnClickListener(v -> startRide());
        Ui.iconText((TextView) findViewById(R.id.btnDetailsChat), R.drawable.ic_rc_chat, 20);
        Ui.iconText((TextView) findViewById(R.id.btnReschedule), R.drawable.ic_rc_alarm, 20);
        Ui.iconText((TextView) findViewById(R.id.btnPreCheck), R.drawable.ic_rc_shield, 20);
        Ui.iconText((TextView) findViewById(R.id.btnStart), R.drawable.ic_rc_speed, 24);
        bind();
    }

    private void bind() {
        long meet = ride.startMillis - START_WINDOW_MS;
        ((TextView) findViewById(R.id.detailsMeeting)).setText(getString(R.string.details_meeting_format, Fmt.dayTime(meet)));
        ((TextView) findViewById(R.id.detailsMeetingSub)).setText(getString(R.string.details_meeting_sub, ride.meetingPoint, Fmt.time(ride.startMillis)));
        ((TextView) findViewById(R.id.detailsRoute)).setText(getString(R.string.details_route_format, Fmt.modeLabel(this, ride.mode), Fmt.km(ride.distanceKm)));
        ((TextView) findViewById(R.id.detailsRouteSub)).setText(getString(R.string.details_route_sub, ride.startName, ride.destination, Fmt.duration(ride.durationMin)));
        ((TextView) findViewById(R.id.detailsStops)).setText(ride.stops.isEmpty() ? getString(R.string.details_no_stops) : android.text.TextUtils.join(" · ", ride.stops));
        RideMapView mini = findViewById(R.id.miniMap);
        mini.setRoutes(Collections.singletonList(new RideMapView.Route(FakeData.route(0.1f, 0.4f * ride.id, 1.8f), true)));
        adapter.notifyDataSetChanged();

        boolean open = System.currentTimeMillis() >= ride.startMillis - START_WINDOW_MS;
        Button start = findViewById(R.id.btnStart);
        start.setVisibility(leader ? View.VISIBLE : View.GONE);
        start.setEnabled(leader && open);
        TextView hint = findViewById(R.id.startHint);
        hint.setVisibility(leader && !open ? View.VISIBLE : View.GONE);
        hint.setText(getString(R.string.details_start_hint, Fmt.time(meet)));
    }

    private void openChat() {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra(Extras.RIDE_ID, ride.id);
        startActivity(intent);
    }

    private void startRide() {
        FakeData.messagesFor(ride.id).add(new ChatMessage(ChatMessage.SYSTEM, "", getString(R.string.details_started), System.currentTimeMillis(), false));
        Intent intent = new Intent(this, LiveRideActivity.class);
        intent.putExtra(Extras.RIDE_ID, ride.id);
        startActivity(intent);
    }

    private void showMemberMenu(View anchor, final Member member) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenuInflater().inflate(R.menu.popup_member, menu.getMenu());
        boolean isSweeper = Member.ROLE_SWEEPER.equals(member.role);
        menu.getMenu().findItem(R.id.action_make_sweeper).setVisible(!isSweeper);
        menu.getMenu().findItem(R.id.action_remove_sweeper).setVisible(isSweeper);
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_make_sweeper) {
                // Un seul serre-file a la fois.
                for (Member m : ride.members) if (Member.ROLE_SWEEPER.equals(m.role)) m.role = Member.ROLE_MEMBER;
                member.role = Member.ROLE_SWEEPER;
                FakeData.messagesFor(ride.id).add(new ChatMessage(ChatMessage.SYSTEM, "", getString(R.string.details_now_sweeper, member.name), System.currentTimeMillis(), false));
            } else {
                member.role = Member.ROLE_MEMBER;
            }
            adapter.notifyDataSetChanged();
            return true;
        });
        menu.show();
    }

    // ---- Reprogrammation : DatePickerDialog puis TimePickerDialog ----
    private void pickNewDate() {
        final Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ride.startMillis);
        new DatePickerDialog(this, R.style.Theme_RideCrew_Picker, (view, y, m, d) -> {
            c.set(y, m, d);
            new TimePickerDialog(this, R.style.Theme_RideCrew_Picker, (v2, h, min) -> {
                c.set(Calendar.HOUR_OF_DAY, h);
                c.set(Calendar.MINUTE, min);
                applyReschedule(c.getTimeInMillis());
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void applyReschedule(long newStart) {
        if (newStart <= System.currentTimeMillis()) {
            Ui.toast(this, R.string.plan_error_past);
            return;
        }
        ride.startMillis = newStart;
        // Tout le monde doit confirmer de nouveau.
        for (Member m : ride.members) {
            if (Member.CONFIRMED.equals(m.status) || Member.MISSED.equals(m.status)) m.status = Member.ACCEPTED;
        }
        FakeData.messagesFor(ride.id).add(new ChatMessage(ChatMessage.SYSTEM, "", getString(R.string.details_rescheduled, Fmt.dayTime(newStart)), System.currentTimeMillis(), false));
        Ui.toast(this, R.string.details_rescheduled_toast);
        bind();
    }

    private void confirmLeave() {
        Ui.show(new AlertDialog.Builder(this)
                .setTitle(leader ? R.string.details_cancel_title : R.string.details_leave_title)
                .setMessage(leader ? R.string.details_cancel_message : R.string.details_leave_message)
                .setPositiveButton(leader ? R.string.details_cancel_ride : R.string.details_leave, (d, w) -> {
                    FakeData.rides.remove(ride);
                    Ui.toast(this, leader ? R.string.details_cancelled : R.string.details_left);
                    finish();
                })
                .setNegativeButton(R.string.action_cancel, null)
                );
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_details, menu);
        menu.findItem(R.id.action_reschedule).setVisible(leader);
        menu.findItem(R.id.action_demo_soon).setVisible(leader);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_reschedule) {
            pickNewDate();
            return true;
        } else if (id == R.id.action_open_chat) {
            openChat();
            return true;
        } else if (id == R.id.action_demo_soon) {
            // Pour la demonstration : ramene le depart a dans 10 minutes pour activer « Démarrer la sortie ».
            ride.startMillis = System.currentTimeMillis() + 10 * 60 * 1000L;
            bind();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
